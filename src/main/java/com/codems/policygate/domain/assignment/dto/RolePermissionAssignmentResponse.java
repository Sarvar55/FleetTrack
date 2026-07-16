package com.codems.policygate.domain.assignment.dto;

import java.time.LocalDateTime;

public record RolePermissionAssignmentResponse(
        Long id,
        Long roleId,
        Long permissionId,
        LocalDateTime assignedAt,
        Long assignedBy,
        LocalDateTime revokedAt,
        Long revokedBy
) {
}
