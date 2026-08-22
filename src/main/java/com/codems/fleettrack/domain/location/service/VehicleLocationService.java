package com.codems.fleettrack.domain.location.service;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.common.exceptions.types.CommonErrorType;
import com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.location.dto.LocationUpdateRequest;
import com.codems.fleettrack.domain.location.dto.VehicleLocationResponse;
import com.codems.fleettrack.domain.location.entity.VehicleLocation;
import com.codems.fleettrack.domain.location.mapper.VehicleLocationMapper;
import com.codems.fleettrack.domain.location.repository.VehicleLocationRepository;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleLocationService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final String LOCATION_TOPIC_PREFIX = "/topic/vehicles/";
    private static final String LOCATION_TOPIC_SUFFIX = "/location";

    private final VehicleLocationRepository vehicleLocationRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleLocationMapper vehicleLocationMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    @CachePut(cacheNames = "latestVehicleLocations", key = "#result.vehicleId()")
    public VehicleLocationResponse updateLocation(LocationUpdateRequest request) {
        ensureVehicleExists(request.vehicleId());

        VehicleLocation location = vehicleLocationMapper.toEntity(request);
        if (location.getRecordedAt() == null) {
            location.setRecordedAt(Instant.now());
        }

        VehicleLocationResponse response = vehicleLocationMapper.toResponse(
                vehicleLocationRepository.save(location)
        );
        messagingTemplate.convertAndSend(topic(request.vehicleId()), response);
        return response;
    }

    @Cacheable(cacheNames = "latestVehicleLocations", key = "#vehicleId")
    public VehicleLocationResponse getLatest(Long vehicleId) {
        ensureVehicleExists(vehicleId);
        return vehicleLocationRepository.findFirstByVehicleIdOrderByRecordedAtDesc(vehicleId)
                .map(vehicleLocationMapper::toResponse)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Vehicle location", vehicleId));
    }

    public PageResponse<VehicleLocationResponse> getHistory(Long vehicleId, int page, int size) {
        ensureVehicleExists(vehicleId);
        validatePageRequest(page, size);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recordedAt"));
        Page<VehicleLocationResponse> result = vehicleLocationRepository
                .findByVehicleId(vehicleId, pageRequest)
                .map(vehicleLocationMapper::toResponse);
        return PageResponse.from(result);
    }

    private void ensureVehicleExists(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw ResourceNotFoundException.forResource("Vehicle", vehicleId);
        }
    }

    private void validatePageRequest(int page, int size) {
        if (page < 0) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Size must be between 1 and " + MAX_PAGE_SIZE);
        }
    }

    private String topic(Long vehicleId) {
        return LOCATION_TOPIC_PREFIX + vehicleId + LOCATION_TOPIC_SUFFIX;
    }
}
