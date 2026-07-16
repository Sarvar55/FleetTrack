package com.codems.policygate.domain.permission.controller;

import com.codems.policygate.common.constants.ApplicationConstants;
import com.codems.policygate.domain.base.BaseResponse;
import com.codems.policygate.domain.base.PageResponse;
import com.codems.policygate.domain.permission.dto.CreatePermissionRequest;
import com.codems.policygate.domain.permission.dto.PermissionResponse;
import com.codems.policygate.domain.permission.dto.UpdatePermissionRequest;
import com.codems.policygate.domain.permission.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "Create a permission",
            description = "Creates a new permission with a unique code and a human-readable description."
    )
    public ResponseEntity<BaseResponse<PermissionResponse>> create(
            @Valid @RequestBody CreatePermissionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(permissionService.create(request), HttpStatus.CREATED));
    }

    @PutMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "Update a permission",
            description = "Updates the description and active status of the permission identified by its ID. "
                    + "The permission code does not change."
    )
    public ResponseEntity<BaseResponse<PermissionResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePermissionRequest request
    ) {
        return ResponseEntity.ok(BaseResponse.success(permissionService.update(id, request)));
    }

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "List permissions",
            description = "Returns permissions as a paginated list. Page size, page number, and sorting can be "
                    + "controlled with query parameters."
    )
    public ResponseEntity<BaseResponse<PageResponse<PermissionResponse>>> list(
            @ParameterObject @PageableDefault(size = 20, sort = {"code", "id"}) Pageable pageable
    ) {
        return ResponseEntity.ok(BaseResponse.success(permissionService.list(pageable)));
    }
}
