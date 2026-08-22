package com.codems.fleettrack.domain.alert.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlert;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import com.codems.fleettrack.domain.alert.mapper.MaintenanceAlertMapper;
import com.codems.fleettrack.domain.alert.messaging.MaintenanceAlertPublisher;
import com.codems.fleettrack.domain.alert.repository.MaintenanceAlertRepository;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MaintenanceAlertServiceTests {

    @Mock
    private MaintenanceAlertRepository maintenanceAlertRepository;

    @Mock
    private MaintenanceAlertPublisher maintenanceAlertPublisher;

    private MaintenanceAlertService maintenanceAlertService;

    @BeforeEach
    void setUp() {
        MaintenanceAlertMapper mapper = Mappers.getMapper(MaintenanceAlertMapper.class);
        maintenanceAlertService = new MaintenanceAlertService(
                maintenanceAlertRepository,
                mapper,
                maintenanceAlertPublisher
        );
    }

    @Test
    void shouldCreateAndBroadcastAlert() {
        MaintenanceRecord record = record();
        when(maintenanceAlertRepository.save(any(MaintenanceAlert.class))).thenAnswer(invocation -> {
            MaintenanceAlert alert = invocation.getArgument(0);
            alert.setId(1L);
            return alert;
        });

        Optional<MaintenanceAlertResponse> result = maintenanceAlertService.createIfAbsent(
                record,
                MaintenanceAlertType.UPCOMING
        );

        assertThat(result).isPresent();
        assertThat(result.orElseThrow().vehicleId()).isEqualTo(9L);
        assertThat(result.orElseThrow().dueDate()).isEqualTo(LocalDate.of(2026, 8, 29));
        verify(maintenanceAlertPublisher).publish(result.orElseThrow());
    }

    @Test
    void shouldNotCreateDuplicateAlert() {
        MaintenanceRecord record = record();
        when(maintenanceAlertRepository.existsByMaintenanceRecordIdAndAlertTypeAndDueDate(
                4L,
                MaintenanceAlertType.UPCOMING,
                LocalDate.of(2026, 8, 29)
        )).thenReturn(true);

        Optional<MaintenanceAlertResponse> result = maintenanceAlertService.createIfAbsent(
                record,
                MaintenanceAlertType.UPCOMING
        );

        assertThat(result).isEmpty();
        verify(maintenanceAlertRepository, never()).save(any());
        verify(maintenanceAlertPublisher, never()).publish(any());
    }

    private MaintenanceRecord record() {
        MaintenanceRecord record = new MaintenanceRecord();
        record.setId(4L);
        record.setVehicleId(9L);
        record.setServiceType("Oil change");
        record.setNextServiceDate(LocalDate.of(2026, 8, 29));
        return record;
    }
}
