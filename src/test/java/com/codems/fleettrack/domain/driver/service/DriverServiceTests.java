package com.codems.fleettrack.domain.driver.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.codems.fleettrack.common.exceptions.types.BaseException;
import com.codems.fleettrack.domain.driver.dto.CreateDriverRequest;
import com.codems.fleettrack.domain.driver.dto.DriverResponse;
import com.codems.fleettrack.domain.driver.entity.Driver;
import com.codems.fleettrack.domain.driver.entity.DriverStatus;
import com.codems.fleettrack.domain.driver.mapper.DriverMapper;
import com.codems.fleettrack.domain.driver.repository.DriverRepository;
import com.codems.fleettrack.domain.driver.repository.DriverSummaryProjection;
import com.codems.fleettrack.domain.vehicle.repository.VehicleRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DriverServiceTests {

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    private DriverService driverService;

    @BeforeEach
    void setUp() {
        DriverMapper mapper = Mappers.getMapper(DriverMapper.class);
        driverService = new DriverService(driverRepository, vehicleRepository, mapper);
    }

    @Test
    void shouldCreateDriverWithoutChangingInputAndWithDefaultStatus() {
        CreateDriverRequest request = new CreateDriverRequest(
                " Ali ",
                " Valiyev ",
                " ALI@EXAMPLE.COM ",
                "+994 50 123 45 67",
                " az-12345 ",
                LocalDate.of(2030, 1, 1),
                null
        );
        when(driverRepository.save(any(Driver.class))).thenAnswer(invocation -> {
            Driver driver = invocation.getArgument(0);
            driver.setId(1L);
            return driver;
        });

        DriverResponse response = driverService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.firstName()).isEqualTo(" Ali ");
        assertThat(response.lastName()).isEqualTo(" Valiyev ");
        assertThat(response.email()).isEqualTo(" ALI@EXAMPLE.COM ");
        assertThat(response.licenseNumber()).isEqualTo(" az-12345 ");
        assertThat(response.status()).isEqualTo(DriverStatus.ACTIVE);
    }

    @Test
    void shouldRejectDuplicateEmail() {
        CreateDriverRequest request = new CreateDriverRequest(
                "Ali", "Valiyev", "ali@example.com", "+994501234567", "AZ-12345",
                LocalDate.of(2030, 1, 1), DriverStatus.ACTIVE
        );
        when(driverRepository.existsByEmail("ali@example.com")).thenReturn(true);

        assertThatThrownBy(() -> driverService.create(request))
                .isInstanceOf(BaseException.class)
                .hasMessageContaining("email already exists");
        verify(driverRepository, never()).save(any());
    }

    @Test
    void shouldPreventDeletingDriverWithAssignedVehicles() {
        Driver driver = new Driver();
        driver.setId(5L);
        when(driverRepository.findById(5L)).thenReturn(Optional.of(driver));
        when(vehicleRepository.existsByAssignedDriverId(5L)).thenReturn(true);

        assertThatThrownBy(() -> driverService.delete(5L))
                .isInstanceOf(BaseException.class)
                .hasMessageContaining("vehicles are assigned");
        verify(driverRepository, never()).delete(any(Driver.class));
    }

    @Test
    void shouldReturnDriverSummary() {
        DriverSummaryProjection projection = org.mockito.Mockito.mock(DriverSummaryProjection.class);
        when(projection.getTotalDrivers()).thenReturn(8L);
        when(projection.getActiveDrivers()).thenReturn(5L);
        when(projection.getInactiveDrivers()).thenReturn(2L);
        when(projection.getSuspendedDrivers()).thenReturn(1L);
        when(projection.getAssignedDrivers()).thenReturn(6L);
        when(projection.getUnassignedDrivers()).thenReturn(2L);
        when(driverRepository.getSummary()).thenReturn(projection);

        var summary = driverService.getSummary();

        assertThat(summary.totalDrivers()).isEqualTo(8L);
        assertThat(summary.activeDrivers()).isEqualTo(5L);
        assertThat(summary.unassignedDrivers()).isEqualTo(2L);
    }
}
