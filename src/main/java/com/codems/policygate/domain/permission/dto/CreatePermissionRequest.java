package com.codems.policygate.domain.permission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreatePermissionRequest(
        @NotBlank(message = "Permission code is required")
        @Size(max = 100, message = "Permission code must be at most 100 characters")
        @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "Permission code must use uppercase letters, digits, and underscores")
        String code,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description
) {
}
