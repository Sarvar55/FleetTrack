package com.codems.fleettrack.domain.maintenance.repository;

import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MaintenanceRecordRepository extends
        JpaRepository<MaintenanceRecord, Long>,
        JpaSpecificationExecutor<MaintenanceRecord> {

    List<MaintenanceRecord> findByNextServiceDateLessThanEqualAndStatusNot(
            LocalDate cutoffDate,
            MaintenanceStatus excludedStatus
    );
}
