package com.codems.policygate.domain.permission.service;

import com.codems.policygate.common.exceptions.types.BaseException;
import com.codems.policygate.common.exceptions.types.CommonErrorType;
import com.codems.policygate.common.exceptions.types.ResourceNotFoundException;
import com.codems.policygate.common.security.config.SecurityExpressions;
import com.codems.policygate.domain.base.PageResponse;
import com.codems.policygate.domain.permission.audit.entity.PermissionChangeAction;
import com.codems.policygate.domain.permission.audit.service.PermissionAuditService;
import com.codems.policygate.domain.permission.dto.CreatePermissionRequest;
import com.codems.policygate.domain.permission.dto.PermissionResponse;
import com.codems.policygate.domain.permission.dto.UpdatePermissionRequest;
import com.codems.policygate.domain.permission.entity.Permission;
import com.codems.policygate.domain.permission.mapper.PermissionMapper;
import com.codems.policygate.domain.permission.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionAuditService permissionAuditService;
    private final PermissionMapper permissionMapper;

    @PreAuthorize(SecurityExpressions.HAS_PERMISSION_CREATE)
    @Transactional
    public PermissionResponse create(CreatePermissionRequest request) {
        if (permissionRepository.existsByCode(request.code())) {
            throw BaseException.of(CommonErrorType.CONFLICT, "Permission already exists: " + request.code());
        }

        Permission permission = permissionRepository.saveAndFlush(
                Permission.create(request.code(), request.description())
        );
        permissionAuditService.record(PermissionChangeAction.CREATED, permission.getId(), null);
        return permissionMapper.toResponse(permission);
    }

    @PreAuthorize(SecurityExpressions.HAS_PERMISSION_UPDATE)
    @CacheEvict(cacheNames = {"permissionAuthorities", "rolePermissions"}, allEntries = true)
    @Transactional
    public PermissionResponse update(Long id, UpdatePermissionRequest request) {
        Permission permission = findById(id);
        permission.update(request.description(), request.active());
        permissionRepository.saveAndFlush(permission);
        permissionAuditService.record(PermissionChangeAction.UPDATED, permission.getId(), null);
        return permissionMapper.toResponse(permission);
    }

    @PreAuthorize(SecurityExpressions.HAS_PERMISSION_READ)
    public PageResponse<PermissionResponse> list(Pageable pageable) {
        return PageResponse.from(permissionRepository.findAll(pageable).map(permissionMapper::toResponse));
    }

    public Permission findById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Permission", id));
    }
}
