package com.codems.fleettrack.domain.maintenance.service;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.common.exceptions.types.CommonErrorType;
import com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.maintenance.dto.CreateMaintenanceRecordRequest;
import com.codems.fleettrack.domain.maintenance.dto.MaintenanceRecordResponse;
import com.codems.fleettrack.domain.maintenance.dto.UpdateMaintenanceRecordRequest;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import com.codems.fleettrack.domain.maintenance.mapper.MaintenanceRecordMapper;
import com.codems.fleettrack.domain.maintenance.repository.MaintenanceRecordRepository;
import com.codems.fleettrack.domain.maintenance.repository.MaintenanceRecordSpecifications;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import java.time.LocalDate;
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
public class MaintenanceRecordService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "vehicleId", "serviceType", "serviceDate", "nextServiceDate", "odometerKm",
            "cost", "serviceProvider", "status", "createdAt", "updatedAt"
    );
    private static final int MAX_PAGE_SIZE = 100;

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final VehicleRepository vehicleRepository;
    private final MaintenanceRecordMapper maintenanceRecordMapper;

    @Transactional
    @CacheEvict(cacheNames = "maintenanceRecords", allEntries = true)
    public MaintenanceRecordResponse create(CreateMaintenanceRecordRequest request) {
        ensureVehicleExists(request.vehicleId());
        validateDates(request.serviceDate(), request.nextServiceDate());

        MaintenanceRecord record = maintenanceRecordMapper.toEntity(request);
        if (record.getStatus() == null) {
            record.setStatus(MaintenanceStatus.SCHEDULED);
        }
        return maintenanceRecordMapper.toResponse(maintenanceRecordRepository.save(record));
    }

    @Cacheable(cacheNames = "maintenanceRecords", key = "#id")
    public MaintenanceRecordResponse getById(Long id) {
        return maintenanceRecordMapper.toResponse(findById(id));
    }

    public PageResponse<MaintenanceRecordResponse> findAll(
            Long vehicleId,
            MaintenanceStatus status,
            String serviceType,
            LocalDate serviceDateFrom,
            LocalDate serviceDateTo,
            LocalDate nextServiceDueBefore,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    ) {
        validatePageRequest(page, size, sortBy);
        validateDateRange(serviceDateFrom, serviceDateTo);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<MaintenanceRecordResponse> result = maintenanceRecordRepository.findAll(
                MaintenanceRecordSpecifications.withFilters(
                        vehicleId, status, serviceType, serviceDateFrom, serviceDateTo, nextServiceDueBefore
                ),
                pageRequest
        ).map(maintenanceRecordMapper::toResponse);
        return PageResponse.from(result);
    }

    @Transactional
    @CacheEvict(cacheNames = "maintenanceRecords", allEntries = true)
    public MaintenanceRecordResponse update(Long id, UpdateMaintenanceRecordRequest request) {
        MaintenanceRecord record = findById(id);
        ensureVehicleExists(request.vehicleId());
        validateDates(request.serviceDate(), request.nextServiceDate());

        maintenanceRecordMapper.update(request, record);
        return maintenanceRecordMapper.toResponse(maintenanceRecordRepository.save(record));
    }

    @Transactional
    @CacheEvict(cacheNames = "maintenanceRecords", allEntries = true)
    public void delete(Long id) {
        maintenanceRecordRepository.delete(findById(id));
    }

    private MaintenanceRecord findById(Long id) {
        return maintenanceRecordRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Maintenance record", id));
    }

    private void ensureVehicleExists(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw ResourceNotFoundException.forResource("Vehicle", vehicleId);
        }
    }

    private void validateDates(LocalDate serviceDate, LocalDate nextServiceDate) {
        if (nextServiceDate != null && nextServiceDate.isBefore(serviceDate)) {
            throw BaseException.of(
                    CommonErrorType.BAD_REQUEST,
                    "Next service date cannot be before service date"
            );
        }
    }

    private void validateDateRange(LocalDate serviceDateFrom, LocalDate serviceDateTo) {
        if (serviceDateFrom != null && serviceDateTo != null && serviceDateFrom.isAfter(serviceDateTo)) {
            throw BaseException.of(
                    CommonErrorType.BAD_REQUEST,
                    "serviceDateFrom cannot be later than serviceDateTo"
            );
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
