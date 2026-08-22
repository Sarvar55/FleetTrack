package com.codems.fleettrack.domain.location.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public record VehicleLocationResponse(
        Long id,
        Long vehicleId,
        BigDecimal latitude,
        BigDecimal longitude,
        BigDecimal speedKph,
        Integer heading,
        Instant recordedAt
) implements Serializable {
}
