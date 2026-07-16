package com.codems.policygate.domain.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.handler;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.codems.policygate.common.config.WebConfig;
import com.codems.policygate.common.constants.ApplicationConstants;
import com.codems.policygate.domain.auth.dto.AuthResponse;
import com.codems.policygate.domain.auth.service.AuthService;
import com.codems.policygate.domain.user.dto.UserResponse;
import java.time.Instant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockServletContext;

class AuthControllerWebMvcTests {

    private MockMvc mockMvc;
    private AuthService authService;
    private AnnotationConfigWebApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.register(AuthController.class, WebConfig.class, TestWebMvcConfiguration.class);
        context.refresh();
        authService = context.getBean(AuthService.class);
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void shouldMapLoginUsingDefaultApiVersion() throws Exception {
        when(authService.login(any())).thenReturn(authResponse());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "user@example.com",
                                  "password": "StrongPassword123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(handler().handlerType(AuthController.class));
    }

    @Test
    void shouldMapLoginUsingExplicitApiVersion() throws Exception {
        when(authService.login(any())).thenReturn(authResponse());

        mockMvc.perform(post("/api/auth/login")
                        .header(ApplicationConstants.API_VERSION_HEADER, ApplicationConstants.DEFAULT_API_VERSION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "user@example.com",
                                  "password": "StrongPassword123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(handler().handlerType(AuthController.class));
    }

    private AuthResponse authResponse() {
        return AuthResponse.of(
                "access-token",
                Instant.parse("2026-07-17T00:00:00Z"),
                new UserResponse(1L, "user", "user@example.com")
        );
    }

    @Configuration
    @EnableWebMvc
    static class TestWebMvcConfiguration {

        @Bean
        AuthService authService() {
            return mock(AuthService.class);
        }
    }
}
