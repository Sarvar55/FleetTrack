package com.codems.policygate.common.security.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.codems.policygate.domain.permission.repository.PermissionRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PermissionAuthorityServiceTests {

    @Mock
    private PermissionRepository permissionRepository;

    private PermissionAuthorityService permissionAuthorityService;

    @BeforeEach
    void setUp() {
        permissionAuthorityService = new PermissionAuthorityService(permissionRepository);
    }

    @Test
    void shouldExposeDistinctPermissionCodesAsAuthorities() {
        when(permissionRepository.findActiveCodesByUserId(1L))
                .thenReturn(List.of("PERMISSION_READ", "ROLE_READ", "ROLE_READ"));

        assertThat(permissionAuthorityService.loadAuthorities(1L))
                .extracting(authority -> authority.getAuthority())
                .containsExactly("PERMISSION_READ", "ROLE_READ");
    }
}
