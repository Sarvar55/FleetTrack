package com.codems.fleettrack.domain.maintenance.dto;

import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateMaintenanceRecordRequest(
        @NotNull Long vehicleId,
        @NotBlank @Size(max = 100) String serviceType,
        @Size(max = 1000) String description,
        @NotNull LocalDate serviceDate,
        LocalDate nextServiceDate,
        @Min(0) Integer odometerKm,
        @DecimalMin(value = "0.00") BigDecimal cost,
        @Size(max = 255) String serviceProvider,
        @NotNull MaintenanceStatus status
) {
}
