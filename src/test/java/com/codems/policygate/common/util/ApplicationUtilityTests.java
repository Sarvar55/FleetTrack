package com.codems.policygate.common.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.codems.policygate.common.security.model.SecurityUser;
import com.codems.policygate.domain.user.entity.User;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class ApplicationUtilityTests {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnTypedCurrentUserAndId() {
        User user = User.of("sarvar", "sarvar@example.com", "encoded-password");
        user.setId(42L);
        SecurityUser principal = SecurityUser.from(user, List.of());
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities())
        );

        assertThat(ApplicationUtility.getCurrentUser()).contains(principal);
        assertThat(ApplicationUtility.getCurrentUserId()).contains(42L);
    }

    @Test
    void shouldReturnEmptyWhenPrincipalHasAnotherType() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("anonymous", null, List.of())
        );

        assertThat(ApplicationUtility.getCurrentUser()).isEmpty();
        assertThat(ApplicationUtility.getCurrentUserId()).isEmpty();
    }
}
