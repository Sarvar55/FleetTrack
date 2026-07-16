package com.codems.policygate.domain.permission.dto;

import jakarta.validation.constraints.Size;

public record UpdatePermissionRequest(
        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        boolean active
) {
}
