package com.codems.policygate.common.security.service;

import com.codems.policygate.domain.permission.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionAuthorityService {

    private final PermissionRepository permissionRepository;

    public List<GrantedAuthority> loadAuthorities(Long userId) {
        return permissionRepository.findActiveCodesByUserId(userId).stream()
                .distinct()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }
}
