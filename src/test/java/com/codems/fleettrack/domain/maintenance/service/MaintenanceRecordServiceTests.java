package com.codems.fleettrack.domain.maintenance.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException;
import com.codems.fleettrack.domain.maintenance.dto.CreateMaintenanceRecordRequest;
import com.codems.fleettrack.domain.maintenance.dto.MaintenanceRecordResponse;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceRecord;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import com.codems.fleettrack.domain.maintenance.mapper.MaintenanceRecordMapper;
import com.codems.fleettrack.domain.maintenance.repository.MaintenanceRecordRepository;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MaintenanceRecordServiceTests {

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    private MaintenanceRecordService maintenanceRecordService;

    @BeforeEach
    void setUp() {
        MaintenanceRecordMapper mapper = Mappers.getMapper(MaintenanceRecordMapper.class);
        maintenanceRecordService = new MaintenanceRecordService(
                maintenanceRecordRepository,
                vehicleRepository,
                mapper
        );
    }

    @Test
    void shouldCreateMaintenanceRecordWithDefaultStatus() {
        CreateMaintenanceRecordRequest request = new CreateMaintenanceRecordRequest(
                10L,
                "Oil change",
                "Engine oil and filter replacement",
                LocalDate.of(2026, 8, 22),
                LocalDate.of(2027, 2, 22),
                45_000,
                new BigDecimal("125.50"),
                "Fleet Service Center",
                null
        );
        when(vehicleRepository.existsById(10L)).thenReturn(true);
        when(maintenanceRecordRepository.save(any(MaintenanceRecord.class))).thenAnswer(invocation -> {
            MaintenanceRecord record = invocation.getArgument(0);
            record.setId(1L);
            return record;
        });

        MaintenanceRecordResponse response = maintenanceRecordService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.vehicleId()).isEqualTo(10L);
        assertThat(response.serviceType()).isEqualTo("Oil change");
        assertThat(response.status()).isEqualTo(MaintenanceStatus.SCHEDULED);
        assertThat(response.cost()).isEqualByComparingTo("125.50");
    }

    @Test
    void shouldRejectUnknownVehicle() {
        CreateMaintenanceRecordRequest request = request(
                LocalDate.of(2026, 8, 22),
                LocalDate.of(2027, 2, 22)
        );
        when(vehicleRepository.existsById(10L)).thenReturn(false);

        assertThatThrownBy(() -> maintenanceRecordService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle not found: 10");
        verify(maintenanceRecordRepository, never()).save(any());
    }

    @Test
    void shouldRejectNextServiceDateBeforeServiceDate() {
        CreateMaintenanceRecordRequest request = request(
                LocalDate.of(2026, 8, 22),
                LocalDate.of(2026, 8, 1)
        );
        when(vehicleRepository.existsById(10L)).thenReturn(true);

        assertThatThrownBy(() -> maintenanceRecordService.create(request))
                .isInstanceOf(BaseException.class)
                .hasMessageContaining("cannot be before service date");
        verify(maintenanceRecordRepository, never()).save(any());
    }

    private CreateMaintenanceRecordRequest request(LocalDate serviceDate, LocalDate nextServiceDate) {
        return new CreateMaintenanceRecordRequest(
                10L,
                "Oil change",
                null,
                serviceDate,
                nextServiceDate,
                null,
                null,
                null,
                MaintenanceStatus.SCHEDULED
        );
    }
}
