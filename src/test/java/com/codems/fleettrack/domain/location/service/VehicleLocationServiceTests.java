package com.codems.fleettrack.domain.location.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException;
import com.codems.fleettrack.domain.location.dto.LocationUpdateRequest;
import com.codems.fleettrack.domain.location.dto.VehicleLocationResponse;
import com.codems.fleettrack.domain.location.entity.VehicleLocation;
import com.codems.fleettrack.domain.location.mapper.VehicleLocationMapper;
import com.codems.fleettrack.domain.location.repository.VehicleLocationRepository;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@ExtendWith(MockitoExtension.class)
class VehicleLocationServiceTests {

    @Mock
    private VehicleLocationRepository vehicleLocationRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    private VehicleLocationService vehicleLocationService;

    @BeforeEach
    void setUp() {
        VehicleLocationMapper mapper = Mappers.getMapper(VehicleLocationMapper.class);
        vehicleLocationService = new VehicleLocationService(
                vehicleLocationRepository,
                vehicleRepository,
                mapper,
                messagingTemplate
        );
    }

    @Test
    void shouldSaveAndBroadcastLocation() {
        Instant recordedAt = Instant.parse("2026-08-22T18:00:00Z");
        LocationUpdateRequest request = new LocationUpdateRequest(
                5L,
                new BigDecimal("40.409264"),
                new BigDecimal("49.867092"),
                new BigDecimal("62.50"),
                120,
                recordedAt
        );
        when(vehicleRepository.existsById(5L)).thenReturn(true);
        when(vehicleLocationRepository.save(any(VehicleLocation.class))).thenAnswer(invocation -> {
            VehicleLocation location = invocation.getArgument(0);
            location.setId(1L);
            return location;
        });

        VehicleLocationResponse response = vehicleLocationService.updateLocation(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.vehicleId()).isEqualTo(5L);
        assertThat(response.latitude()).isEqualByComparingTo("40.409264");
        assertThat(response.recordedAt()).isEqualTo(recordedAt);
        verify(messagingTemplate).convertAndSend("/topic/vehicles/5/location", response);
    }

    @Test
    void shouldSetCurrentTimeWhenRecordedAtIsMissing() {
        LocationUpdateRequest request = new LocationUpdateRequest(
                5L,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                null,
                null,
                null
        );
        when(vehicleRepository.existsById(5L)).thenReturn(true);
        when(vehicleLocationRepository.save(any(VehicleLocation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VehicleLocationResponse response = vehicleLocationService.updateLocation(request);

        assertThat(response.recordedAt()).isNotNull();
    }

    @Test
    void shouldRejectUnknownVehicle() {
        LocationUpdateRequest request = new LocationUpdateRequest(
                99L,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                null,
                null,
                Instant.now()
        );
        when(vehicleRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> vehicleLocationService.updateLocation(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle not found: 99");
    }
}
