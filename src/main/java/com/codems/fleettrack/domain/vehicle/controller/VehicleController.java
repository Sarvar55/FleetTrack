package com.codems.fleettrack.domain.vehicle.controller;

import com.codems.fleettrack.common.constants.ApplicationConstants;
import com.codems.fleettrack.domain.base.BaseResponse;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.vehicle.dto.CreateVehicleRequest;
import com.codems.fleettrack.domain.vehicle.dto.UpdateVehicleRequest;
import com.codems.fleettrack.domain.vehicle.dto.VehicleResponse;
import com.codems.fleettrack.domain.vehicle.dto.VehicleSummaryResponse;
import com.codems.fleettrack.domain.vehicle.entity.VehicleStatus;
import com.codems.fleettrack.domain.vehicle.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
@Tag(name = "Vehicles", description = "Vehicle registration and fleet inventory operations")
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Create a vehicle")
    public ResponseEntity<BaseResponse<VehicleResponse>> create(
            @Valid @RequestBody CreateVehicleRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(vehicleService.create(request), HttpStatus.CREATED));
    }

    @GetMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Get a vehicle by id")
    public BaseResponse<VehicleResponse> getById(@PathVariable Long id) {
        return BaseResponse.success(vehicleService.getById(id));
    }

    @GetMapping(value = "/summary", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Get cached vehicle summary")
    public BaseResponse<VehicleSummaryResponse> getSummary() {
        return BaseResponse.success(vehicleService.getSummary());
    }

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Filter, sort, and paginate vehicles")
    public BaseResponse<PageResponse<VehicleResponse>> findAll(
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) Integer modelYear,
            @RequestParam(required = false) Long assignedDriverId,
            @RequestParam(required = false) String make,
            @RequestParam(required = false) String model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction
    ) {
        return BaseResponse.success(vehicleService.findAll(
                status, modelYear, assignedDriverId, make, model, page, size, sortBy, direction
        ));
    }

    @PutMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Update a vehicle")
    public BaseResponse<VehicleResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVehicleRequest request
    ) {
        return BaseResponse.success(vehicleService.update(id, request));
    }

    @DeleteMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Delete a vehicle")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
