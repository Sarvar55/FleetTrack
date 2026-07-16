package com.codems.policygate.domain.assignment.repository;

import com.codems.policygate.domain.assignment.entity.RolePermissionAssignment;
import com.codems.policygate.domain.permission.entity.Permission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePermissionAssignmentRepository extends JpaRepository<RolePermissionAssignment, Long> {

    @Query("""
            select case when count(assignment) > 0 then true else false end
            from RolePermissionAssignment assignment
            where assignment.role.id = :roleId
              and assignment.permission.id = :permissionId
              and assignment.revokedAt is null
            """)
    boolean existsActive(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    @Query("""
            select assignment
            from RolePermissionAssignment assignment
            where assignment.role.id = :roleId
              and assignment.permission.id = :permissionId
              and assignment.revokedAt is null
            """)
    Optional<RolePermissionAssignment> findActive(
            @Param("roleId") Long roleId,
            @Param("permissionId") Long permissionId
    );

    @Query("""
            select permission
            from RolePermissionAssignment assignment
            join assignment.permission permission
            where assignment.role.id = :roleId
              and assignment.revokedAt is null
              and permission.active = true
            order by permission.code, permission.id
            """)
    List<Permission> findActivePermissionsByRoleId(@Param("roleId") Long roleId);
}
