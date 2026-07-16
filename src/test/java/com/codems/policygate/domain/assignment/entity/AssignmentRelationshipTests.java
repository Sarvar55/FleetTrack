package com.codems.policygate.domain.assignment.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.codems.policygate.domain.permission.entity.Permission;
import com.codems.policygate.domain.role.entity.Role;
import com.codems.policygate.domain.user.entity.User;
import org.junit.jupiter.api.Test;

class AssignmentRelationshipTests {

    @Test
    void shouldSynchronizeUserAndRoleRelationship() {
        User user = User.of("sarvar", "sarvar@example.com", "password");
        Role role = Role.create("ADMIN", "Administrator");

        UserRoleAssignment assignment = UserRoleAssignment.assign(user, role);

        assertThat(user.getRoleAssignments()).containsExactly(assignment);
        assertThat(user.getRoles()).containsExactly(role);
        assertThat(role.getUserAssignments()).containsExactly(assignment);
        assertThat(role.getUsers()).containsExactly(user);
    }

    @Test
    void shouldSynchronizeRoleAndPermissionRelationship() {
        Role role = Role.create("TASK_MANAGER", "Task manager");
        Permission permission = Permission.create("TASK_CREATE", "Create tasks");

        RolePermissionAssignment assignment = RolePermissionAssignment.assign(role, permission);

        assertThat(role.getPermissionAssignments()).containsExactly(assignment);
        assertThat(role.getPermissions()).containsExactly(permission);
        assertThat(permission.getRoleAssignments()).containsExactly(assignment);
        assertThat(permission.getRoles()).containsExactly(role);
    }

    @Test
    void shouldExcludeRevokedAssignmentsFromConvenienceViews() {
        User user = User.of("sarvar", "sarvar@example.com", "password");
        Role role = Role.create("ADMIN", "Administrator");
        UserRoleAssignment assignment = UserRoleAssignment.assign(user, role);

        assignment.revoke(1L);

        assertThat(user.getRoles()).isEmpty();
        assertThat(role.getUsers()).isEmpty();
        assertThat(user.getRoleAssignments()).containsExactly(assignment);
    }
}
