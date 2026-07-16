package com.codems.policygate.domain.permission.entity;

import com.codems.policygate.domain.base.BaseEntity;
import com.codems.policygate.domain.assignment.entity.RolePermissionAssignment;
import com.codems.policygate.domain.role.entity.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "permissions")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Permission extends BaseEntity {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String code;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "permission")
    @Getter(AccessLevel.NONE)
    private List<RolePermissionAssignment> roleAssignments = new ArrayList<>();

    public static Permission create(String code, String description) {
        Permission permission = new Permission();
        permission.code = code;
        permission.description = description;
        return permission;
    }

    public void update(String description, boolean active) {
        this.description = description;
        this.active = active;
    }

    public List<RolePermissionAssignment> getRoleAssignments() {
        return List.copyOf(roleAssignments);
    }

    public List<Role> getRoles() {
        return roleAssignments.stream()
                .filter(RolePermissionAssignment::isActive)
                .map(RolePermissionAssignment::getRole)
                .filter(Role::isActive)
                .toList();
    }

    public void addRoleAssignment(RolePermissionAssignment assignment) {
        if (roleAssignments.stream().noneMatch(existing -> existing == assignment)) {
            roleAssignments.add(assignment);
        }
    }
}
