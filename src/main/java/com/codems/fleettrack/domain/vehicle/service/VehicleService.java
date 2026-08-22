package com.codems.fleettrack.domain.vehicle.service;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.common.exceptions.types.CommonErrorType;
import com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.driver.repository.DriverRepository;
import com.codems.fleettrack.domain.vehicle.dto.CreateVehicleRequest;
import com.codems.fleettrack.domain.vehicle.dto.UpdateVehicleRequest;
import com.codems.fleettrack.domain.vehicle.dto.VehicleResponse;
import com.codems.fleettrack.domain.vehicle.dto.VehicleSummaryResponse;
import com.codems.fleettrack.domain.vehicle.entity.Vehicle;
import com.codems.fleettrack.domain.vehicle.entity.VehicleStatus;
import com.codems.fleettrack.domain.vehicle.mapper.VehicleMapper;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import com.codems.fleettrack.domain.vehicle.repository.VehicleSpecifications;
import com.codems.fleettrack.domain.vehicle.repository.VehicleSummaryProjection;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "make", "model", "modelYear", "licensePlate", "status", "createdAt", "updatedAt"
    );
    private static final int MAX_PAGE_SIZE = 100;

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleMapper vehicleMapper;

    @Transactional
    @CacheEvict(cacheNames = {"vehicles", "vehicleSummaries", "driverSummaries"}, allEntries = true)
    public VehicleResponse create(CreateVehicleRequest request) {
        ensureLicensePlateAvailable(request.licensePlate(), null);
        ensureAssignedDriverExists(request.assignedDriverId());

        Vehicle vehicle = vehicleMapper.toEntity(request);
        if (vehicle.getStatus() == null) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
        }
        return vehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Cacheable(cacheNames = "vehicles", key = "#id")
    public VehicleResponse getById(Long id) {
        return vehicleMapper.toResponse(findById(id));
    }

    @Cacheable(cacheNames = "vehicleSummaries", key = "'all'")
    public VehicleSummaryResponse getSummary() {
        VehicleSummaryProjection summary = vehicleRepository.getSummary();
        return new VehicleSummaryResponse(
                summary.getTotalVehicles(),
                summary.getAvailableVehicles(),
                summary.getInUseVehicles(),
                summary.getMaintenanceVehicles(),
                summary.getOutOfServiceVehicles(),
                summary.getAssignedVehicles(),
                summary.getUnassignedVehicles()
        );
    }

    public PageResponse<VehicleResponse> findAll(
            VehicleStatus status,
            Integer modelYear,
            Long assignedDriverId,
            String make,
            String model,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    ) {
        validatePageRequest(page, size, sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<VehicleResponse> result = vehicleRepository.findAll(
                VehicleSpecifications.withFilters(status, modelYear, assignedDriverId, make, model),
                pageRequest
        ).map(vehicleMapper::toResponse);
        return PageResponse.from(result);
    }

    @Transactional
    @CacheEvict(cacheNames = {"vehicles", "vehicleSummaries", "driverSummaries"}, allEntries = true)
    public VehicleResponse update(Long id, UpdateVehicleRequest request) {
        Vehicle vehicle = findById(id);
        ensureLicensePlateAvailable(request.licensePlate(), id);
        ensureAssignedDriverExists(request.assignedDriverId());

        vehicleMapper.update(request, vehicle);
        return vehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    @CacheEvict(cacheNames = {"vehicles", "vehicleSummaries", "driverSummaries"}, allEntries = true)
    public void delete(Long id) {
        vehicleRepository.delete(findById(id));
    }

    private Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Vehicle", id));
    }

    private void ensureLicensePlateAvailable(String licensePlate, Long currentVehicleId) {
        boolean exists = currentVehicleId == null
                ? vehicleRepository.existsByLicensePlate(licensePlate)
                : vehicleRepository.existsByLicensePlateAndIdNot(licensePlate, currentVehicleId);
        if (exists) {
            throw BaseException.of(CommonErrorType.CONFLICT, "License plate already exists: " + licensePlate);
        }
    }

    private void ensureAssignedDriverExists(Long assignedDriverId) {
        if (assignedDriverId != null && !driverRepository.existsById(assignedDriverId)) {
            throw ResourceNotFoundException.forResource("Driver", assignedDriverId);
        }
    }

    private void validatePageRequest(int page, int size, String sortBy) {
        if (page < 0) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw BaseException.of(CommonErrorType.BAD_REQUEST, "Unsupported sort field: " + sortBy);
        }
    }

}
