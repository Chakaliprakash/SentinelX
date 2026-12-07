package com.sentinelx.auth.service;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.sentinelx.auth.model.*;
import com.sentinelx.auth.repository.RoleRepository;

@Configuration
public class RoleDataInitializer {
    @Bean
    ApplicationRunner seedRoles(RoleRepository roles) {
        return args -> {
            for (RoleName name : RoleName.values()) {
                if (roles.findByName(name).isEmpty()) {
                    roles.save(new Role(name));
                }
            }
        };
    }
}