package com.codems.fleettrack.domain.driver.dto;

import com.codems.fleettrack.domain.driver.entity.DriverStatus;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record DriverResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String licenseNumber,
        LocalDate licenseExpiryDate,
        DriverStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) implements Serializable {
}
