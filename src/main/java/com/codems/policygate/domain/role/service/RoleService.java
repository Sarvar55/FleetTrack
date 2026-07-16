package com.codems.policygate.domain.role.service;

import com.codems.policygate.common.exceptions.types.BaseException;
import com.codems.policygate.common.exceptions.types.CommonErrorType;
import com.codems.policygate.common.exceptions.types.ResourceNotFoundException;
import com.codems.policygate.common.security.config.SecurityExpressions;
import com.codems.policygate.domain.base.PageResponse;
import com.codems.policygate.domain.role.dto.CreateRoleRequest;
import com.codems.policygate.domain.role.dto.RoleResponse;
import com.codems.policygate.domain.role.dto.UpdateRoleRequest;
import com.codems.policygate.domain.role.entity.Role;
import com.codems.policygate.domain.role.mapper.RoleMapper;
import com.codems.policygate.domain.role.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @PreAuthorize(SecurityExpressions.HAS_ROLE_CREATE)
    @Transactional
    @CacheEvict(cacheNames = "roles", allEntries = true)
    public RoleResponse create(CreateRoleRequest request) {
        if (roleRepository.existsByName(request.name())) {
            throw BaseException.of(CommonErrorType.CONFLICT, "Role already exists: " + request.name());
        }

        return roleMapper.toResponse(roleRepository.saveAndFlush(Role.create(request.name(), request.description())));
    }

    @PreAuthorize(SecurityExpressions.HAS_ROLE_UPDATE)
    @CacheEvict(cacheNames = {"permissionAuthorities", "roles", "userRoles"}, allEntries = true)
    @Transactional
    public RoleResponse update(Long id, UpdateRoleRequest request) {
        Role role = findById(id);
        if (roleRepository.existsByNameAndIdNot(request.name(), id)) {
            throw BaseException.of(CommonErrorType.CONFLICT, "Role already exists: " + request.name());
        }

        role.update(request.name(), request.description(), request.active());
        roleRepository.saveAndFlush(role);
        return roleMapper.toResponse(role);
    }

    @PreAuthorize(SecurityExpressions.HAS_ROLE_READ)
    @Cacheable(
            cacheNames = "roles",
            key = "#pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort"
    )
    public PageResponse<RoleResponse> list(Pageable pageable) {
        return PageResponse.from(roleRepository.findAll(pageable).map(roleMapper::toResponse));
    }

    public Role findById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forResource("Role", id));
    }
}
