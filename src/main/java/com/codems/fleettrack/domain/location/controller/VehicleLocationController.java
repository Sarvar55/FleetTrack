package com.codems.fleettrack.domain.location.controller;

import com.codems.fleettrack.common.constants.ApplicationConstants;
import com.codems.fleettrack.domain.base.BaseResponse;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.location.dto.LocationUpdateRequest;
import com.codems.fleettrack.domain.location.dto.VehicleLocationResponse;
import com.codems.fleettrack.domain.location.service.VehicleLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicle-locations")
@RequiredArgsConstructor
@Tag(name = "Vehicle Locations", description = "Live vehicle location and GPS history operations")
public class VehicleLocationController {

    private final VehicleLocationService vehicleLocationService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Store and broadcast a vehicle location")
    public ResponseEntity<BaseResponse<VehicleLocationResponse>> updateLocation(
            @Valid @RequestBody LocationUpdateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(vehicleLocationService.updateLocation(request), HttpStatus.CREATED));
    }

    @GetMapping(value = "/{vehicleId}/latest", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Get the latest known vehicle location")
    public BaseResponse<VehicleLocationResponse> getLatest(@PathVariable Long vehicleId) {
        return BaseResponse.success(vehicleLocationService.getLatest(vehicleId));
    }

    @GetMapping(value = "/{vehicleId}/history", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Get paginated vehicle location history")
    public BaseResponse<PageResponse<VehicleLocationResponse>> getHistory(
            @PathVariable Long vehicleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return BaseResponse.success(vehicleLocationService.getHistory(vehicleId, page, size));
    }
}
