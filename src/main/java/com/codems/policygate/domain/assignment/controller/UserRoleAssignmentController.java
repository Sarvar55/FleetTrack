package com.codems.policygate.domain.assignment.controller;

import com.codems.policygate.common.constants.ApplicationConstants;
import com.codems.policygate.domain.assignment.dto.AssignRoleRequest;
import com.codems.policygate.domain.assignment.dto.UserRoleAssignmentResponse;
import com.codems.policygate.domain.assignment.service.AssignmentService;
import com.codems.policygate.domain.base.BaseResponse;
import com.codems.policygate.domain.role.dto.RoleResponse;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/users/{userId}/roles")
@RequiredArgsConstructor
public class UserRoleAssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "Assign a role to a user",
            description = "Assigns an active role to an active user. The request body contains the role ID, and the "
                    + "user ID is taken from the URL."
    )
    public ResponseEntity<BaseResponse<UserRoleAssignmentResponse>> assign(
            @PathVariable Long userId,
            @Valid @RequestBody AssignRoleRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(
                        assignmentService.assignRoleToUser(userId, request.roleId()),
                        HttpStatus.CREATED
                ));
    }

    @DeleteMapping(value = "/{roleId}", version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "Remove a role from a user",
            description = "Removes the specified active role assignment from the user. The user and role are "
                    + "identified by the IDs in the URL."
    )
    public ResponseEntity<BaseResponse<UserRoleAssignmentResponse>> revoke(
            @PathVariable Long userId,
            @PathVariable Long roleId
    ) {
        return ResponseEntity.ok(BaseResponse.success(assignmentService.revokeRoleFromUser(userId, roleId)));
    }

    @GetMapping(version = ApplicationConstants.DEFAULT_API_VERSION)
    @Operation(
            summary = "List a user's roles",
            description = "Returns all roles that are currently assigned to the user identified by the URL."
    )
    public ResponseEntity<BaseResponse<List<RoleResponse>>> list(@PathVariable Long userId) {
        return ResponseEntity.ok(BaseResponse.success(assignmentService.listUserRoles(userId)));
    }
}
