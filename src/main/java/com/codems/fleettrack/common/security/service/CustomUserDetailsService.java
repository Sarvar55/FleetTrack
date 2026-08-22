package com.codems.fleettrack.common.security.service;

import com.codems.fleettrack.common.security.model.SecurityUser;
import com.codems.fleettrack.domain.user.entity.User;
import com.codems.fleettrack.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    @Override
    public SecurityUser loadUserByUsername(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return SecurityUser.from(user);
    }
}
