package com.codems.fleettrack.domain.driver.dto;

import java.io.Serializable;

public record DriverSummaryResponse(
        long totalDrivers,
        long activeDrivers,
        long inactiveDrivers,
        long suspendedDrivers,
        long assignedDrivers,
        long unassignedDrivers
) implements Serializable {
}
