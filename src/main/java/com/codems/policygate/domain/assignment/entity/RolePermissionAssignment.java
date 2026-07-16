package com.codems.policygate.domain.assignment.entity;

import com.codems.policygate.domain.base.BaseEntity;
import com.codems.policygate.domain.permission.entity.Permission;
import com.codems.policygate.domain.role.entity.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "role_permission_assignments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class RolePermissionAssignment extends BaseEntity {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false, updatable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "permission_id", nullable = false, updatable = false)
    private Permission permission;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "revoked_by")
    private Long revokedBy;

    public static RolePermissionAssignment assign(Role role, Permission permission) {
        RolePermissionAssignment assignment = new RolePermissionAssignment();
        assignment.role = Objects.requireNonNull(role, "role must not be null");
        assignment.permission = Objects.requireNonNull(permission, "permission must not be null");
        role.addPermissionAssignment(assignment);
        permission.addRoleAssignment(assignment);
        return assignment;
    }

    public void revoke(Long actorUserId) {
        if (revokedAt == null) {
            revokedAt = LocalDateTime.now();
            revokedBy = actorUserId;
        }
    }

    public boolean isActive() {
        return revokedAt == null;
    }
}
