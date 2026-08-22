package com.codems.fleettrack.common.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.maintenance-alert")
public record MaintenanceAlertProperties(
        @Min(0) int daysAhead,
        @NotBlank String cron,
        @NotBlank String zone
) {
}
