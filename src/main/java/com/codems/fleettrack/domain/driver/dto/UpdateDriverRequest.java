package com.codems.fleettrack.domain.driver.dto;

import com.codems.fleettrack.domain.driver.entity.DriverStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateDriverRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank
        @Size(max = 30)
        @Pattern(regexp = "^[+0-9() -]{7,30}$", message = "must be a valid phone number")
        String phone,
        @NotBlank
        @Size(max = 50)
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "must contain only letters, numbers, or hyphens")
        String licenseNumber,
        @NotNull LocalDate licenseExpiryDate,
        @NotNull DriverStatus status
) {
}
