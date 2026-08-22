package com.codems.fleettrack.domain.alert.repository;

import com.codems.fleettrack.domain.alert.entity.MaintenanceAlert;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MaintenanceAlertRepository extends
        JpaRepository<MaintenanceAlert, Long>,
        JpaSpecificationExecutor<MaintenanceAlert> {

    boolean existsByMaintenanceRecordIdAndAlertTypeAndDueDate(
            Long maintenanceRecordId,
            MaintenanceAlertType alertType,
            LocalDate dueDate
    );
}
