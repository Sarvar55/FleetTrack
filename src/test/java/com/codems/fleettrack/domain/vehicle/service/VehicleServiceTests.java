package com.codems.fleettrack.domain.vehicle.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.driver.repository.DriverRepository;
import com.codems.fleettrack.domain.vehicle.dto.CreateVehicleRequest;
import com.codems.fleettrack.domain.vehicle.dto.VehicleResponse;
import com.codems.fleettrack.domain.vehicle.entity.Vehicle;
import com.codems.fleettrack.domain.vehicle.entity.VehicleStatus;
import com.codems.fleettrack.domain.vehicle.mapper.VehicleMapper;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import com.codems.fleettrack.domain.vehicle.repository.VehicleSummaryProjection;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTests {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DriverRepository driverRepository;

    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        VehicleMapper mapper = Mappers.getMapper(VehicleMapper.class);
        vehicleService = new VehicleService(vehicleRepository, driverRepository, mapper);
    }

    @Test
    void shouldCreateVehicleWithoutChangingInputAndWithDefaultStatus() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                " Toyota ", " Corolla ", 2024, " 10 aa 123 ", null, null
        );
        when(vehicleRepository.existsByLicensePlate(" 10 aa 123 ")).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
            Vehicle vehicle = invocation.getArgument(0);
            vehicle.setId(1L);
            return vehicle;
        });

        VehicleResponse response = vehicleService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.make()).isEqualTo(" Toyota ");
        assertThat(response.model()).isEqualTo(" Corolla ");
        assertThat(response.licensePlate()).isEqualTo(" 10 aa 123 ");
        assertThat(response.status()).isEqualTo(VehicleStatus.AVAILABLE);
    }

    @Test
    void shouldRejectDuplicateLicensePlate() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "Toyota", "Corolla", 2024, "10-AA-123", VehicleStatus.AVAILABLE, null
        );
        when(vehicleRepository.existsByLicensePlate("10-AA-123")).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.create(request))
                .isInstanceOf(BaseException.class)
                .hasMessageContaining("License plate already exists");
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldApplyPaginationAndSorting() {
        Vehicle vehicle = Vehicle.create(
                "Toyota", "Corolla", 2024, "10-AA-123", VehicleStatus.IN_USE, 7L
        );
        vehicle.setId(1L);
        when(vehicleRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(vehicle)));

        PageResponse<VehicleResponse> response = vehicleService.findAll(
                VehicleStatus.IN_USE, 2024, 7L, "toy", "cor", 0, 10, "modelYear",
                org.springframework.data.domain.Sort.Direction.DESC
        );

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(vehicleRepository).findAll(any(Specification.class), pageableCaptor.capture());
        assertThat(response.content()).hasSize(1);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageableCaptor.getValue().getSort().getOrderFor("modelYear").isDescending()).isTrue();
    }

    @Test
    void shouldRejectUnsupportedSortField() {
        assertThatThrownBy(() -> vehicleService.findAll(
                null, null, null, null, null, 0, 20, "password", org.springframework.data.domain.Sort.Direction.ASC
        )).isInstanceOf(BaseException.class)
                .hasMessageContaining("Unsupported sort field");
    }

    @Test
    void shouldRejectUnknownAssignedDriver() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "Toyota", "Corolla", 2024, "10-AA-999", VehicleStatus.AVAILABLE, 99L
        );
        when(driverRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> vehicleService.create(request))
                .isInstanceOf(com.codems.fleettrack.common.exceptions.types.ResourceNotFoundException.class)
                .hasMessageContaining("Driver not found: 99");
    }

    @Test
    void shouldReturnVehicleSummary() {
        VehicleSummaryProjection projection = org.mockito.Mockito.mock(VehicleSummaryProjection.class);
        when(projection.getTotalVehicles()).thenReturn(10L);
        when(projection.getAvailableVehicles()).thenReturn(4L);
        when(projection.getInUseVehicles()).thenReturn(3L);
        when(projection.getMaintenanceVehicles()).thenReturn(2L);
        when(projection.getOutOfServiceVehicles()).thenReturn(1L);
        when(projection.getAssignedVehicles()).thenReturn(6L);
        when(projection.getUnassignedVehicles()).thenReturn(4L);
        when(vehicleRepository.getSummary()).thenReturn(projection);

        var summary = vehicleService.getSummary();

        assertThat(summary.totalVehicles()).isEqualTo(10L);
        assertThat(summary.maintenanceVehicles()).isEqualTo(2L);
        assertThat(summary.assignedVehicles()).isEqualTo(6L);
    }
}
