package com.codems.fleettrack.domain.alert.controller;

import com.codems.fleettrack.common.constants.ApplicationConstants;
import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import com.codems.fleettrack.domain.alert.service.MaintenanceAlertService;
import com.codems.fleettrack.domain.base.BaseResponse;
import com.codems.fleettrack.domain.base.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/maintenance-alerts")
@RequiredArgsConstructor
@Tag(name = "Maintenance Alerts", description = "Scheduled vehicle maintenance notifications")
public class MaintenanceAlertController {

    private final MaintenanceAlertService maintenanceAlertService;

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Filter and paginate maintenance alerts")
    public BaseResponse<PageResponse<MaintenanceAlertResponse>> findAll(
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) MaintenanceAlertType alertType,
            @RequestParam(required = false) Boolean acknowledged,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction
    ) {
        return BaseResponse.success(maintenanceAlertService.findAll(
                vehicleId, alertType, acknowledged, page, size, sortBy, direction
        ));
    }

    @PatchMapping(value = "/{id}/acknowledge", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(summary = "Acknowledge a maintenance alert")
    public BaseResponse<MaintenanceAlertResponse> acknowledge(@PathVariable Long id) {
        return BaseResponse.success(maintenanceAlertService.acknowledge(id));
    }
}
