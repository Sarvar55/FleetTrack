package com.codems.policygate.domain.permission.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public record PermissionResponse(
        Long id,
        String code,
        String description,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdBy,
        Long updatedBy
) implements Serializable {
}
