package com.codems.policygate.domain.permission.repository;

import com.codems.policygate.domain.permission.entity.Permission;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    boolean existsByCode(String code);

    Optional<Permission> findByIdAndActiveTrue(Long id);

    @Cacheable(cacheNames = "permissionAuthorities", key = "#userId")
    @Query("""
            select distinct permission.code
            from UserRoleAssignment userRole
            join userRole.role role
            join role.permissionAssignments rolePermission
            join rolePermission.permission permission
            where userRole.user.id = :userId
              and userRole.revokedAt is null
              and role.active = true
              and rolePermission.revokedAt is null
              and permission.active = true
            order by permission.code
            """)
    List<String> findActiveCodesByUserId(@Param("userId") Long userId);
}
