package com.codems.policygate.domain.assignment.dto;

import jakarta.validation.constraints.NotNull;

public record AssignPermissionRequest(
        @NotNull(message = "Permission ID is required")
        Long permissionId
) {
}
