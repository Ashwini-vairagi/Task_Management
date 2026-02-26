package com.intelliaTech.taskManagement.config;

import com.intelliaTech.taskManagement.repository.UserRepository;
import com.intelliaTech.taskManagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        log.info("Loading user by email: {}", email);

        return userRepository.findByEmail(email)
                .filter(user -> {
                    if (!user.getIsActive()) {
                        log.error("User is deactivated: {}", email);
                        throw new UsernameNotFoundException(
                                "User is deactivated: " + email
                        );
                    }
                    return true;
                })
                .map(CustomUserDetails::new)
                .orElseThrow(() -> {
                    log.error("User not found: {}", email);
                    return new UsernameNotFoundException(
                            "User not found: " + email
                    );
                });
    }
}
