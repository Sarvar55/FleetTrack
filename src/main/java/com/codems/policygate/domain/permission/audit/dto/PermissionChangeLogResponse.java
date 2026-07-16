package com.codems.policygate.domain.permission.audit.dto;

import com.codems.policygate.domain.permission.audit.entity.PermissionChangeAction;
import com.codems.policygate.domain.permission.audit.entity.PermissionChangeLog;

import java.time.LocalDateTime;

public record PermissionChangeLogResponse(
        Long id,
        PermissionChangeAction action,
        Long permissionId,
        Long roleId,
        Long actorUserId,
        LocalDateTime changedAt
) {
    public static PermissionChangeLogResponse from(PermissionChangeLog log) {
        return new PermissionChangeLogResponse(
                log.getId(),
                log.getAction(),
                log.getPermissionId(),
                log.getRoleId(),
                log.getActorUserId(),
                log.getChangedAt()
        );
    }
}
