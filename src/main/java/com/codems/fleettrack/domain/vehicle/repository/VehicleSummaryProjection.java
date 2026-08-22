package com.codems.fleettrack.domain.vehicle.repository;

public interface VehicleSummaryProjection {

    Long getTotalVehicles();

    Long getAvailableVehicles();

    Long getInUseVehicles();

    Long getMaintenanceVehicles();

    Long getOutOfServiceVehicles();

    Long getAssignedVehicles();

    Long getUnassignedVehicles();
}
