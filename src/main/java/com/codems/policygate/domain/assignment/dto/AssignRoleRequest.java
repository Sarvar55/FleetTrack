package com.codems.policygate.domain.assignment.dto;

import jakarta.validation.constraints.NotNull;

public record AssignRoleRequest(
        @NotNull(message = "Role ID is required")
        Long roleId
) {
}
