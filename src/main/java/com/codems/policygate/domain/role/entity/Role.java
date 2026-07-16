package com.codems.policygate.domain.role.entity;

import com.codems.policygate.domain.base.BaseEntity;
import com.codems.policygate.domain.assignment.entity.RolePermissionAssignment;
import com.codems.policygate.domain.assignment.entity.UserRoleAssignment;
import com.codems.policygate.domain.permission.entity.Permission;
import com.codems.policygate.domain.user.entity.User;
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
@Table(name = "roles")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Role extends BaseEntity {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "role")
    @Getter(AccessLevel.NONE)
    private List<UserRoleAssignment> userAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "role")
    @Getter(AccessLevel.NONE)
    private List<RolePermissionAssignment> permissionAssignments = new ArrayList<>();

    public static Role create(String name, String description) {
        Role role = new Role();
        role.name = name;
        role.description = description;
        return role;
    }

    public void update(String name, String description, boolean active) {
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public List<UserRoleAssignment> getUserAssignments() {
        return List.copyOf(userAssignments);
    }

    public List<User> getUsers() {
        return userAssignments.stream()
                .filter(UserRoleAssignment::isActive)
                .map(UserRoleAssignment::getUser)
                .filter(User::isEnabled)
                .toList();
    }

    public List<RolePermissionAssignment> getPermissionAssignments() {
        return List.copyOf(permissionAssignments);
    }

    public List<Permission> getPermissions() {
        return permissionAssignments.stream()
                .filter(RolePermissionAssignment::isActive)
                .map(RolePermissionAssignment::getPermission)
                .filter(Permission::isActive)
                .toList();
    }

    public void addUserAssignment(UserRoleAssignment assignment) {
        if (userAssignments.stream().noneMatch(existing -> existing == assignment)) {
            userAssignments.add(assignment);
        }
    }

    public void addPermissionAssignment(RolePermissionAssignment assignment) {
        if (permissionAssignments.stream().noneMatch(existing -> existing == assignment)) {
            permissionAssignments.add(assignment);
        }
    }
}
