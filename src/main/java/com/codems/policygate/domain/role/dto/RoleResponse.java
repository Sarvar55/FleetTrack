package com.codems.policygate.domain.role.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public record RoleResponse(
        Long id,
        String name,
        String description,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdBy,
        Long updatedBy
) implements Serializable {
}
