package com.codems.policygate.domain.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateRoleRequest(
        @NotBlank(message = "Role name is required")
        @Size(max = 100, message = "Role name must be at most 100 characters")
        @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "Role name must use uppercase letters, digits, and underscores")
        String name,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        boolean active
) {
}
