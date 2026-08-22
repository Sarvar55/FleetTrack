package com.codems.fleettrack.domain.vehicle.dto;

import java.io.Serializable;

public record VehicleSummaryResponse(
        long totalVehicles,
        long availableVehicles,
        long inUseVehicles,
        long maintenanceVehicles,
        long outOfServiceVehicles,
        long assignedVehicles,
        long unassignedVehicles
) implements Serializable {
}
