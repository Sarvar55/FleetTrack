package com.codems.fleettrack.domain.driver.controller;

import com.codems.fleettrack.common.constants.ApplicationConstants;
import com.codems.fleettrack.domain.base.BaseResponse;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.driver.dto.CreateDriverRequest;
import com.codems.fleettrack.domain.driver.dto.DriverResponse;
import com.codems.fleettrack.domain.driver.dto.UpdateDriverRequest;
import com.codems.fleettrack.domain.driver.dto.DriverSummaryResponse;
import com.codems.fleettrack.domain.driver.entity.DriverStatus;
import com.codems.fleettrack.domain.driver.service.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/drivers")
@RequiredArgsConstructor
@Tag(name = "Drivers", description = "Driver profiles, contact details, and license operations")
public class DriverController {

    private final DriverService driverService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Create a driver profile")
    public ResponseEntity<BaseResponse<DriverResponse>> create(
            @Valid @RequestBody CreateDriverRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(driverService.create(request), HttpStatus.CREATED));
    }

    @GetMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Get a driver by id")
    public BaseResponse<DriverResponse> getById(@PathVariable Long id) {
        return BaseResponse.success(driverService.getById(id));
    }

    @GetMapping(value = "/summary", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Get cached driver summary")
    public BaseResponse<DriverSummaryResponse> getSummary() {
        return BaseResponse.success(driverService.getSummary());
    }

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Filter, sort, and paginate drivers")
    public BaseResponse<PageResponse<DriverResponse>> findAll(
            @RequestParam(required = false) DriverStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate licenseExpiresBefore,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate licenseExpiresAfter,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction
    ) {
        return BaseResponse.success(driverService.findAll(
                status, licenseExpiresBefore, licenseExpiresAfter, search, page, size, sortBy, direction
        ));
    }

    @PutMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Update a driver profile")
    public BaseResponse<DriverResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDriverRequest request
    ) {
        return BaseResponse.success(driverService.update(id, request));
    }

    @DeleteMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Delete an unassigned driver")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        driverService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
