package com.codems.fleettrack.domain.maintenance.dto;

import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MaintenanceRecordResponse(
        Long id,
        Long vehicleId,
        String serviceType,
        String description,
        LocalDate serviceDate,
        LocalDate nextServiceDate,
        Integer odometerKm,
        BigDecimal cost,
        String serviceProvider,
        MaintenanceStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) implements Serializable {
}
