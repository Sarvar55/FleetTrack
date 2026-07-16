package com.codems.policygate.domain.assignment.repository;

import com.codems.policygate.domain.assignment.entity.UserRoleAssignment;
import com.codems.policygate.domain.role.entity.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoleAssignmentRepository extends JpaRepository<UserRoleAssignment, Long> {

    @Query("""
            select case when count(assignment) > 0 then true else false end
            from UserRoleAssignment assignment
            where assignment.user.id = :userId
              and assignment.role.id = :roleId
              and assignment.revokedAt is null
            """)
    boolean existsActive(@Param("userId") Long userId, @Param("roleId") Long roleId);

    @Query("""
            select assignment
            from UserRoleAssignment assignment
            where assignment.user.id = :userId
              and assignment.role.id = :roleId
              and assignment.revokedAt is null
            """)
    Optional<UserRoleAssignment> findActive(@Param("userId") Long userId, @Param("roleId") Long roleId);

    @Query("""
            select role
            from UserRoleAssignment assignment
            join assignment.role role
            where assignment.user.id = :userId
              and assignment.revokedAt is null
              and role.active = true
            order by role.name, role.id
            """)
    List<Role> findActiveRolesByUserId(@Param("userId") Long userId);
}
