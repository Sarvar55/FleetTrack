package com.codems.fleettrack.common.websocket;

import com.codems.fleettrack.common.security.model.SecurityUser;
import com.codems.fleettrack.common.security.service.CustomUserDetailsService;
import com.codems.fleettrack.common.security.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtStompChannelInterceptor implements ChannelInterceptor {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() != StompCommand.CONNECT) {
            return message;
        }

        String header = accessor.getFirstNativeHeader(AUTHORIZATION_HEADER);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            throw new AccessDeniedException("Missing WebSocket access token");
        }

        String token = header.substring(BEARER_PREFIX.length());
        if (!jwtService.isValid(token)) {
            throw new AccessDeniedException("Invalid WebSocket access token");
        }

        SecurityUser user = userDetailsService.loadUserByUsername(jwtService.extractSubject(token));
        if (!user.isEnabled() || !user.isAccountNonLocked()) {
            throw new AccessDeniedException("WebSocket user is not active");
        }

        accessor.setUser(UsernamePasswordAuthenticationToken.authenticated(
                user,
                null,
                user.getAuthorities()
        ));
        return message;
    }
}
