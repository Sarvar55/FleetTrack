package com.codems.fleettrack.domain.vehicle.repository;

import com.codems.fleettrack.domain.vehicle.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    boolean existsByLicensePlate(String licensePlate);

    boolean existsByLicensePlateAndIdNot(String licensePlate, Long id);

    boolean existsByAssignedDriverId(Long assignedDriverId);

    @Query(value = """
            select
                count(*) as "totalVehicles",
                count(*) filter (where status = 'AVAILABLE') as "availableVehicles",
                count(*) filter (where status = 'IN_USE') as "inUseVehicles",
                count(*) filter (where status = 'MAINTENANCE') as "maintenanceVehicles",
                count(*) filter (where status = 'OUT_OF_SERVICE') as "outOfServiceVehicles",
                count(*) filter (where assigned_driver_id is not null) as "assignedVehicles",
                count(*) filter (where assigned_driver_id is null) as "unassignedVehicles"
            from vehicles
            """, nativeQuery = true)
    VehicleSummaryProjection getSummary();
}
