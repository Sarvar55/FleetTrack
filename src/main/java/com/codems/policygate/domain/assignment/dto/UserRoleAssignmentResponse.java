package com.codems.policygate.domain.assignment.dto;

import java.time.LocalDateTime;

public record UserRoleAssignmentResponse(
        Long id,
        Long userId,
        Long roleId,
        LocalDateTime assignedAt,
        Long assignedBy,
        LocalDateTime revokedAt,
        Long revokedBy
) {
}
