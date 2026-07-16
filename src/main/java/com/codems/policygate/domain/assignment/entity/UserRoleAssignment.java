package com.codems.policygate.domain.assignment.entity;

import com.codems.policygate.domain.base.BaseEntity;
import com.codems.policygate.domain.role.entity.Role;
import com.codems.policygate.domain.user.entity.User;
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
@Table(name = "user_role_assignments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class UserRoleAssignment extends BaseEntity {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false, updatable = false)
    private Role role;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "revoked_by")
    private Long revokedBy;

    public static UserRoleAssignment assign(User user, Role role) {
        UserRoleAssignment assignment = new UserRoleAssignment();
        assignment.user = Objects.requireNonNull(user, "user must not be null");
        assignment.role = Objects.requireNonNull(role, "role must not be null");
        user.addRoleAssignment(assignment);
        role.addUserAssignment(assignment);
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
