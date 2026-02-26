package com.intelliaTech.taskManagement.config;

import com.intelliaTech.taskManagement.entity.User;
import com.intelliaTech.taskManagement.enums.Role;
import com.intelliaTech.taskManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // Check if admin already exists
        if (userRepository.existsByEmail("admin@taskmanager.com")) {
            log.info("Admin already exists — skipping creation");
            return;
        }

        // Create Admin
        User admin = User.builder() //Builder pattern → clean object creation
                .name("Admin")
                .email("admin@taskmanager.com")
                .password(passwordEncoder.encode("Admin@1234"))
                .role(Role.ADMIN)
                .isActive(true)
                .isPasswordChanged(true)  // Admin no need to change password
                .build();

        userRepository.save(admin);
        log.info("Admin created successfully!");
        log.info("Email: admin@taskmanager.com");
        log.info("Password: Admin@1234");

    }
}
