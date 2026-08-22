package com.codems.fleettrack.common.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.codems.fleettrack.common.security.model.SecurityUser;
import com.codems.fleettrack.domain.user.entity.User;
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
        SecurityUser principal = SecurityUser.from(user);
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
