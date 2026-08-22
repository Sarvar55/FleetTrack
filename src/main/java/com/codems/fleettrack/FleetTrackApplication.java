package com.codems.fleettrack;

import com.codems.fleettrack.common.config.properties.CorsConfigProperties;
import com.codems.fleettrack.common.config.properties.JwtProperties;
import com.codems.fleettrack.common.config.properties.MaintenanceAlertProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties({
        CorsConfigProperties.class,
        JwtProperties.class,
        MaintenanceAlertProperties.class
})
public class FleetTrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(FleetTrackApplication.class, args);
    }

}
