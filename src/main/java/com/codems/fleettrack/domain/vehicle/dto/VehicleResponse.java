package com.codems.fleettrack.domain.vehicle.dto;

import com.codems.fleettrack.domain.vehicle.entity.VehicleStatus;
import java.io.Serializable;
import java.time.LocalDateTime;

public record VehicleResponse(
        Long id,
        String make,
        String model,
        Integer modelYear,
        String licensePlate,
        VehicleStatus status,
        Long assignedDriverId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) implements Serializable {
}
