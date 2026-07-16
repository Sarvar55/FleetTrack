package com.codems.policygate.domain.assignment.controller;

import com.codems.policygate.common.constants.ApplicationConstants;
import com.codems.policygate.domain.assignment.dto.AssignPermissionRequest;
import com.codems.policygate.domain.assignment.dto.RolePermissionAssignmentResponse;
import com.codems.policygate.domain.assignment.service.AssignmentService;
import com.codems.policygate.domain.base.BaseResponse;
import com.codems.policygate.domain.permission.dto.PermissionResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/roles/{roleId}/permissions")
@RequiredArgsConstructor
public class RolePermissionAssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    public ResponseEntity<BaseResponse<RolePermissionAssignmentResponse>> assign(
            @PathVariable Long roleId,
            @Valid @RequestBody AssignPermissionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(
                        assignmentService.assignPermissionToRole(roleId, request.permissionId()),
                        HttpStatus.CREATED
                ));
    }

    @DeleteMapping(value = "/{permissionId}", version = ApplicationConstants.DEFAULT_API_VERSION)
    public ResponseEntity<BaseResponse<RolePermissionAssignmentResponse>> revoke(
            @PathVariable Long roleId,
            @PathVariable Long permissionId
    ) {
        return ResponseEntity.ok(BaseResponse.success(
                assignmentService.revokePermissionFromRole(roleId, permissionId)
        ));
    }

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    public ResponseEntity<BaseResponse<List<PermissionResponse>>> list(@PathVariable Long roleId) {
        return ResponseEntity.ok(BaseResponse.success(assignmentService.listRolePermissions(roleId)));
    }
}
