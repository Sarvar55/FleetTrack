package com.codems.fleettrack.domain.alert.service;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.common.exceptions.types.CommonErrorType;
import com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException;
import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlert;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import com.codems.fleettrack.domain.alert.mapper.MaintenanceAlertMapper;
import com.codems.fleettrack.domain.alert.messaging.MaintenanceAlertPublisher;
import com.codems.fleettrack.domain.alert.repository.MaintenanceAlertRepository;
import com.codems.fleettrack.domain.alert.repository.MaintenanceAlertSpecifications;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaintenanceAlertService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "vehicleId", "alertType", "dueDate", "acknowledged", "createdAt"
    );

    private final MaintenanceAlertRepository maintenanceAlertRepository;
    private final MaintenanceAlertMapper maintenanceAlertMapper;
    private final MaintenanceAlertPublisher maintenanceAlertPublisher;

    @Transactional
    public Optional<MaintenanceAlertResponse> createIfAbsent(
            MaintenanceRecord record,
            MaintenanceAlertType alertType
    ) {
        LocalDate dueDate = record.getNextServiceDate();
        if (maintenanceAlertRepository.existsByMaintenanceRecordIdAndAlertTypeAndDueDate(
                record.getId(), alertType, dueDate
        )) {
            return Optional.empty();
        }

        MaintenanceAlert alert = new MaintenanceAlert();
        alert.setMaintenanceRecordId(record.getId());
        alert.setVehicleId(record.getVehicleId());
        alert.setAlertType(alertType);
        alert.setDueDate(dueDate);
        alert.setMessage(message(record, alertType));
        alert.setCreatedAt(Instant.now());

        MaintenanceAlertResponse response = maintenanceAlertMapper.toResponse(
                maintenanceAlertRepository.save(alert)
        );
        maintenanceAlertPublisher.publish(response);
        return Optional.of(response);
    }

    public PageResponse<MaintenanceAlertResponse> findAll(
            Long vehicleId,
            MaintenanceAlertType alertType,
            Boolean acknowledged,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    ) {
        validatePageRequest(page, size, sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<MaintenanceAlertResponse> result = maintenanceAlertRepository.findAll(
                MaintenanceAlertSpecifications.withFilters(vehicleId, alertType, acknowledged),
                pageRequest
        ).map(maintenanceAlertMapper::toResponse);
        return PageResponse.from(result);
    }

    @Transactional
    public MaintenanceAlertResponse acknowledge(Long id) {
        MaintenanceAlert alert = maintenanceAlertRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Maintenance alert", id));
        if (!alert.isAcknowledged()) {
            alert.setAcknowledged(true);
            alert.setAcknowledgedAt(Instant.now());
            maintenanceAlertRepository.save(alert);
        }
        return maintenanceAlertMapper.toResponse(alert);
    }

    private String message(MaintenanceRecord record, MaintenanceAlertType alertType) {
        String prefix = alertType == MaintenanceAlertType.OVERDUE
                ? "Maintenance overdue"
                : "Maintenance due soon";
        return prefix + " for vehicle " + record.getVehicleId()
                + ": " + record.getServiceType()
                + " (due " + record.getNextServiceDate() + ")";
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
