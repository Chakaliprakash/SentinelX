package com.sentinelx.auth.service;

import java.nio.charset.StandardCharsets;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sentinelx.auth.model.Role;
import com.sentinelx.auth.model.RoleName;
import com.sentinelx.auth.model.User;
import com.sentinelx.auth.repository.RoleRepository;
import com.sentinelx.auth.repository.UserRepository;

@Configuration
public class RoleDataInitializer {
    @Bean
    ApplicationRunner seedRolesAndInitialAdmin(RoleRepository roles, UserRepository users,
                                                PasswordEncoder passwordEncoder, Environment environment) {
        return args -> {
            for (RoleName name : RoleName.values()) {
                if (roles.findByName(name).isEmpty()) {
                    roles.save(new Role(name));
                }
            }

            String email = environment.getProperty("SENTINELX_ADMIN_EMAIL");
            String password = environment.getProperty("SENTINELX_ADMIN_PASSWORD");
            String fullName = environment.getProperty("SENTINELX_ADMIN_NAME", "SentinelX Admin");
            if (email == null || email.isBlank() || password == null || password.isBlank()) return;
            if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException("Initial admin password must be 12 to 72 UTF-8 bytes");
            }

            String normalizedEmail = email.trim().toLowerCase();
            if (users.existsByEmailIgnoreCase(normalizedEmail)) return;

            Role adminRole = roles.findByName(RoleName.ADMIN)
                    .orElseThrow(() -> new IllegalStateException("ADMIN role could not be initialized"));
            users.save(new User(fullName.trim(), normalizedEmail,
                    passwordEncoder.encode(password), adminRole));
        };
    }
}