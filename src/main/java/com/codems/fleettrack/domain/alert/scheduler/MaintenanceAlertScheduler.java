package com.codems.fleettrack.domain.alert.scheduler;

import com.codems.fleettrack.common.config.properties.MaintenanceAlertProperties;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import com.codems.fleettrack.domain.alert.service.MaintenanceAlertService;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import com.codems.fleettrack.domain.maintenance.repository.MaintenanceRecordRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaintenanceAlertScheduler {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenanceAlertService maintenanceAlertService;
    private final MaintenanceAlertProperties properties;

    @Scheduled(cron = "${app.maintenance-alert.cron}", zone = "${app.maintenance-alert.zone}")
    public void scanDueMaintenance() {
        LocalDate today = LocalDate.now(ZoneId.of(properties.zone()));
        int created = scan(today);
        log.info("Maintenance alert scan completed: {} new alerts", created);
    }

    int scan(LocalDate today) {
        LocalDate cutoffDate = today.plusDays(properties.daysAhead());
        List<MaintenanceRecord> records = maintenanceRecordRepository
                .findByNextServiceDateLessThanEqualAndStatusNot(cutoffDate, MaintenanceStatus.CANCELLED);

        int created = 0;
        for (MaintenanceRecord record : records) {
            MaintenanceAlertType type = record.getNextServiceDate().isBefore(today)
                    ? MaintenanceAlertType.OVERDUE
                    : MaintenanceAlertType.UPCOMING;
            if (maintenanceAlertService.createIfAbsent(record, type).isPresent()) {
                created++;
            }
        }
        return created;
    }
}
