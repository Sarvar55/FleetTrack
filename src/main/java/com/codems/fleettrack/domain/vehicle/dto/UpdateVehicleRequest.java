package com.codems.fleettrack.domain.vehicle.dto;

import com.codems.fleettrack.domain.vehicle.entity.VehicleStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateVehicleRequest(
        @NotBlank @Size(max = 100) String make,
        @NotBlank @Size(max = 100) String model,
        @NotNull @Min(1886) @Max(2100) Integer modelYear,
        @NotBlank
        @Size(max = 20)
        @Pattern(regexp = "^[A-Za-z0-9 -]+$", message = "must contain only letters, numbers, spaces, or hyphens")
        String licensePlate,
        @NotNull VehicleStatus status,
        Long assignedDriverId
) {
}
