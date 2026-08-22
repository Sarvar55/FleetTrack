package com.codems.fleettrack.domain.maintenance.controller;

import com.codems.fleettrack.common.constants.ApplicationConstants;
import com.codems.fleettrack.domain.base.BaseResponse;
import com.codems.fleettrack.domain.base.PageResponse;
import com.codems.fleettrack.domain.maintenance.dto.CreateMaintenanceRecordRequest;
import com.codems.fleettrack.domain.maintenance.dto.MaintenanceRecordResponse;
import com.codems.fleettrack.domain.maintenance.dto.UpdateMaintenanceRecordRequest;
import com.codems.fleettrack.domain.maintenance.entity.MaintenanceStatus;
import com.codems.fleettrack.domain.maintenance.service.MaintenanceRecordService;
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
@RequestMapping("/maintenance-records")
@RequiredArgsConstructor
@Tag(name = "Maintenance", description = "Vehicle maintenance and service history operations")
public class MaintenanceRecordController {

    private final MaintenanceRecordService maintenanceRecordService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Create a maintenance record")
    public ResponseEntity<BaseResponse<MaintenanceRecordResponse>> create(
            @Valid @RequestBody CreateMaintenanceRecordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(maintenanceRecordService.create(request), HttpStatus.CREATED));
    }

    @GetMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Get a maintenance record by id")
    public BaseResponse<MaintenanceRecordResponse> getById(@PathVariable Long id) {
        return BaseResponse.success(maintenanceRecordService.getById(id));
    }

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Filter, sort, and paginate maintenance records")
    public BaseResponse<PageResponse<MaintenanceRecordResponse>> findAll(
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) MaintenanceStatus status,
            @RequestParam(required = false) String serviceType,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate serviceDateFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate serviceDateTo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate nextServiceDueBefore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "serviceDate") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction
    ) {
        return BaseResponse.success(maintenanceRecordService.findAll(
                vehicleId,
                status,
                serviceType,
                serviceDateFrom,
                serviceDateTo,
                nextServiceDueBefore,
                page,
                size,
                sortBy,
                direction
        ));
    }

    @PutMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Update a maintenance record")
    public BaseResponse<MaintenanceRecordResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMaintenanceRecordRequest request
    ) {
        return BaseResponse.success(maintenanceRecordService.update(id, request));
    }

    @DeleteMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Delete a maintenance record")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        maintenanceRecordService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
