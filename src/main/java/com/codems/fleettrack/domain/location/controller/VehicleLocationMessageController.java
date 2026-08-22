package com.codems.fleettrack.domain.location.controller;

import com.codems.fleettrack.domain.location.dto.LocationUpdateRequest;
import com.codems.fleettrack.domain.location.service.VehicleLocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class VehicleLocationMessageController {

    private final VehicleLocationService vehicleLocationService;

    @MessageMapping("/vehicle-locations/update")
    public void updateLocation(@Valid LocationUpdateRequest request) {
        vehicleLocationService.updateLocation(request);
    }
}
