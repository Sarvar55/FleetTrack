package com.codems.fleettrack.domain.driver.repository;

import com.codems.fleettrack.domain.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);

    @Query(value = """
            select
                count(*) as "totalDrivers",
                count(*) filter (where d.status = 'ACTIVE') as "activeDrivers",
                count(*) filter (where d.status = 'INACTIVE') as "inactiveDrivers",
                count(*) filter (where d.status = 'SUSPENDED') as "suspendedDrivers",
                count(*) filter (
                    where exists (select 1 from vehicles v where v.assigned_driver_id = d.id)
                ) as "assignedDrivers",
                count(*) filter (
                    where not exists (select 1 from vehicles v where v.assigned_driver_id = d.id)
                ) as "unassignedDrivers"
            from drivers d
            """, nativeQuery = true)
    DriverSummaryProjection getSummary();
}
