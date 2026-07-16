package com.codems.policygate.domain.permission.audit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Entity
@Immutable
@Table(name = "permission_change_logs")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PermissionChangeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 40)
    private PermissionChangeAction action;

    @Column(name = "permission_id", nullable = false, updatable = false)
    private Long permissionId;

    @Column(name = "role_id", updatable = false)
    private Long roleId;

    @CreatedBy
    @Column(name = "actor_user_id", updatable = false)
    private Long actorUserId;

    @CreatedDate
    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    public static PermissionChangeLog of(
            PermissionChangeAction action,
            Long permissionId,
            Long roleId
    ) {
        PermissionChangeLog log = new PermissionChangeLog();
        log.action = action;
        log.permissionId = permissionId;
        log.roleId = roleId;
        return log;
    }
}
