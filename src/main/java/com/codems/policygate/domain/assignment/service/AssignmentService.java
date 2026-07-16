package com.codems.policygate.domain.assignment.service;

import com.codems.policygate.common.exceptions.types.BaseException;
import com.codems.policygate.common.exceptions.types.CommonErrorType;
import com.codems.policygate.common.exceptions.types.ResourceNotFoundException;
import com.codems.policygate.common.security.config.SecurityExpressions;
import com.codems.policygate.common.util.ApplicationUtility;
import com.codems.policygate.domain.assignment.dto.RolePermissionAssignmentResponse;
import com.codems.policygate.domain.assignment.dto.UserRoleAssignmentResponse;
import com.codems.policygate.domain.assignment.entity.RolePermissionAssignment;
import com.codems.policygate.domain.assignment.entity.UserRoleAssignment;
import com.codems.policygate.domain.assignment.repository.RolePermissionAssignmentRepository;
import com.codems.policygate.domain.assignment.repository.UserRoleAssignmentRepository;
import com.codems.policygate.domain.permission.audit.entity.PermissionChangeAction;
import com.codems.policygate.domain.permission.audit.service.PermissionAuditService;
import com.codems.policygate.domain.permission.dto.PermissionResponse;
import com.codems.policygate.domain.permission.entity.Permission;
import com.codems.policygate.domain.permission.mapper.PermissionMapper;
import com.codems.policygate.domain.permission.repository.PermissionRepository;
import com.codems.policygate.domain.role.dto.RoleResponse;
import com.codems.policygate.domain.role.entity.Role;
import com.codems.policygate.domain.role.mapper.RoleMapper;
import com.codems.policygate.domain.role.repository.RoleRepository;
import com.codems.policygate.domain.user.entity.User;
import com.codems.policygate.domain.user.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleAssignmentRepository userRoleRepository;
    private final RolePermissionAssignmentRepository rolePermissionRepository;
    private final PermissionAuditService permissionAuditService;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    @PreAuthorize(SecurityExpressions.HAS_USER_ROLE_ASSIGN)
    @CacheEvict(cacheNames = {"permissionAuthorities", "userRoles"}, key = "#userId")
    @Transactional
    public UserRoleAssignmentResponse assignRoleToUser(Long userId, Long roleId) {
        User user = userRepository.findByIdAndEnabledTrue(userId)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Active user", userId));

        Role role = roleRepository.findByIdAndActiveTrue(roleId)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Active role", roleId));


        if (userRoleRepository.existsActive(userId, roleId)) {
            throw BaseException.of(CommonErrorType.CONFLICT, "Role is already assigned to the user");
        }

        UserRoleAssignment assignment = userRoleRepository.saveAndFlush(UserRoleAssignment.assign(user, role));
        return toResponse(assignment);
    }

    @PreAuthorize(SecurityExpressions.HAS_USER_ROLE_REVOKE)
    @CacheEvict(cacheNames = {"permissionAuthorities", "userRoles"}, key = "#userId")
    @Transactional
    public UserRoleAssignmentResponse revokeRoleFromUser(Long userId, Long roleId) {
        UserRoleAssignment assignment = userRoleRepository.findActive(userId, roleId)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Active user-role assignment", roleId));

        assignment.revoke(requiredActorId());
        userRoleRepository.saveAndFlush(assignment);
        return toResponse(assignment);
    }

    @PreAuthorize(SecurityExpressions.HAS_ROLE_READ)
    @Cacheable(cacheNames = "userRoles", key = "#userId")
    public List<RoleResponse> listUserRoles(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw ResourceNotFoundException.forResource("User", userId);
        }
        return userRoleRepository.findActiveRolesByUserId(userId).stream()
                .map(roleMapper::toResponse)
                .toList();
    }

    @PreAuthorize(SecurityExpressions.HAS_ROLE_PERMISSION_ASSIGN)
    @Caching(evict = {
            @CacheEvict(cacheNames = "permissionAuthorities", allEntries = true),
            @CacheEvict(cacheNames = "rolePermissions", key = "#roleId")
    })
    @Transactional
    public RolePermissionAssignmentResponse assignPermissionToRole(Long roleId, Long permissionId) {
        Role role = roleRepository.findByIdAndActiveTrue(roleId)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Active role", roleId));
        Permission permission = permissionRepository.findByIdAndActiveTrue(permissionId)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Active permission", permissionId));

        if (rolePermissionRepository.existsActive(roleId, permissionId)) {
            throw BaseException.of(CommonErrorType.CONFLICT, "Permission is already assigned to the role");
        }

        RolePermissionAssignment assignment = rolePermissionRepository.saveAndFlush(
                RolePermissionAssignment.assign(role, permission)
        );
        permissionAuditService.record(
                PermissionChangeAction.ASSIGNED_TO_ROLE,
                permissionId,
                roleId
        );
        return toResponse(assignment);
    }

    @PreAuthorize(SecurityExpressions.HAS_ROLE_PERMISSION_REVOKE)
    @Caching(evict = {
            @CacheEvict(cacheNames = "permissionAuthorities", allEntries = true),
            @CacheEvict(cacheNames = "rolePermissions", key = "#roleId")
    })
    @Transactional
    public RolePermissionAssignmentResponse revokePermissionFromRole(Long roleId, Long permissionId) {
        RolePermissionAssignment assignment = rolePermissionRepository
                .findActive(roleId, permissionId)
                .orElseThrow(() -> ResourceNotFoundException.forResource(
                        "Active role-permission assignment",
                        permissionId
                ));

        assignment.revoke(requiredActorId());
        rolePermissionRepository.saveAndFlush(assignment);
        permissionAuditService.record(
                PermissionChangeAction.REMOVED_FROM_ROLE,
                permissionId,
                roleId
        );
        return toResponse(assignment);
    }

    @PreAuthorize(SecurityExpressions.HAS_PERMISSION_READ)
    @Cacheable(cacheNames = "rolePermissions", key = "#roleId")
    public List<PermissionResponse> listRolePermissions(Long roleId) {
        if (!roleRepository.existsById(roleId)) {
            throw ResourceNotFoundException.forResource("Role", roleId);
        }
        return rolePermissionRepository.findActivePermissionsByRoleId(roleId).stream()
                .map(permissionMapper::toResponse)
                .toList();
    }

    private Long requiredActorId() {
        return ApplicationUtility.getCurrentUserId()
                .orElseThrow(() -> BaseException.of(CommonErrorType.UNAUTHORIZED));
    }

    private UserRoleAssignmentResponse toResponse(UserRoleAssignment assignment) {
        return new UserRoleAssignmentResponse(
                assignment.getId(),
                assignment.getUser().getId(),
                assignment.getRole().getId(),
                assignment.getCreatedAt(),
                assignment.getCreatedBy(),
                assignment.getRevokedAt(),
                assignment.getRevokedBy()
        );
    }

    private RolePermissionAssignmentResponse toResponse(RolePermissionAssignment assignment) {
        return new RolePermissionAssignmentResponse(
                assignment.getId(),
                assignment.getRole().getId(),
                assignment.getPermission().getId(),
                assignment.getCreatedAt(),
                assignment.getCreatedBy(),
                assignment.getRevokedAt(),
                assignment.getRevokedBy()
        );
    }
}
