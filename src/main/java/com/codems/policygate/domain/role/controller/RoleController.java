package com.codems.policygate.domain.role.controller;

import com.codems.policygate.common.constants.ApplicationConstants;
import com.codems.policygate.domain.base.BaseResponse;
import com.codems.policygate.domain.base.PageResponse;
import com.codems.policygate.domain.role.dto.CreateRoleRequest;
import com.codems.policygate.domain.role.dto.RoleResponse;
import com.codems.policygate.domain.role.dto.UpdateRoleRequest;
import com.codems.policygate.domain.role.service.RoleService;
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
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "Create a role",
            description = "Creates a new role with a unique name and a human-readable description."
    )
    public ResponseEntity<BaseResponse<RoleResponse>> create(@Valid @RequestBody CreateRoleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(roleService.create(request), HttpStatus.CREATED));
    }

    @PutMapping(value = "/{id}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "Update a role",
            description = "Updates the name, description, and active status of the role identified by its ID."
    )
    public ResponseEntity<BaseResponse<RoleResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request
    ) {
        return ResponseEntity.ok(BaseResponse.success(roleService.update(id, request)));
    }

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "List roles",
            description = "Returns roles as a paginated list. Page size, page number, and sorting can be controlled "
                    + "with query parameters."
    )
    public ResponseEntity<BaseResponse<PageResponse<RoleResponse>>> list(
            @ParameterObject @PageableDefault(size = 20, sort = {"name", "id"}) Pageable pageable
    ) {
        return ResponseEntity.ok(BaseResponse.success(roleService.list(pageable)));
    }
}
