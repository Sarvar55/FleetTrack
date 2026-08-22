package com.codems.fleettrack.domain.alert.dto;

import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;

public record MaintenanceAlertResponse(
        Long id,
        Long maintenanceRecordId,
        Long vehicleId,
        MaintenanceAlertType alertType,
        LocalDate dueDate,
        String message,
        boolean acknowledged,
        Instant acknowledgedAt,
        Instant createdAt
) implements Serializable {
}
