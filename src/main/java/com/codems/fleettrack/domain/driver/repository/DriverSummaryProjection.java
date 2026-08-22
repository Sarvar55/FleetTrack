package com.codems.fleettrack.domain.driver.repository;

public interface DriverSummaryProjection {

    Long getTotalDrivers();

    Long getActiveDrivers();

    Long getInactiveDrivers();

    Long getSuspendedDrivers();

    Long getAssignedDrivers();

    Long getUnassignedDrivers();
}
