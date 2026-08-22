package com.codems.fleettrack.domain.alert.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codems.fleettrack.common.config.properties.MaintenanceAlertProperties;
import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import com.codems.fleettrack.domain.alert.service.MaintenanceAlertService;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import com.codems.fleettrack.domain.maintenance.repository.MaintenanceRecordRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MaintenanceAlertSchedulerTests {

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Mock
    private MaintenanceAlertService maintenanceAlertService;

    private MaintenanceAlertScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new MaintenanceAlertScheduler(
                maintenanceRecordRepository,
                maintenanceAlertService,
                new MaintenanceAlertProperties(7, "0 0 8 * * *", "Asia/Baku")
        );
    }

    @Test
    void shouldCreateUpcomingAndOverdueAlerts() {
        LocalDate today = LocalDate.of(2026, 8, 22);
        MaintenanceRecord overdue = record(1L, today.minusDays(1));
        MaintenanceRecord upcoming = record(2L, today.plusDays(5));
        when(maintenanceRecordRepository.findByNextServiceDateLessThanEqualAndStatusNot(
                today.plusDays(7), MaintenanceStatus.CANCELLED
        )).thenReturn(List.of(overdue, upcoming));
        when(maintenanceAlertService.createIfAbsent(overdue, MaintenanceAlertType.OVERDUE))
                .thenReturn(Optional.of(response(1L, MaintenanceAlertType.OVERDUE)));
        when(maintenanceAlertService.createIfAbsent(upcoming, MaintenanceAlertType.UPCOMING))
                .thenReturn(Optional.of(response(2L, MaintenanceAlertType.UPCOMING)));

        int created = scheduler.scan(today);

        assertThat(created).isEqualTo(2);
        verify(maintenanceAlertService).createIfAbsent(overdue, MaintenanceAlertType.OVERDUE);
        verify(maintenanceAlertService).createIfAbsent(upcoming, MaintenanceAlertType.UPCOMING);
    }

    private MaintenanceRecord record(Long id, LocalDate dueDate) {
        MaintenanceRecord record = new MaintenanceRecord();
        record.setId(id);
        record.setVehicleId(8L);
        record.setServiceType("Inspection");
        record.setNextServiceDate(dueDate);
        return record;
    }

    private MaintenanceAlertResponse response(Long recordId, MaintenanceAlertType type) {
        return new MaintenanceAlertResponse(
                recordId,
                recordId,
                8L,
                type,
                LocalDate.of(2026, 8, 22),
                "alert",
                false,
                null,
                null
        );
    }
}
