package com.sentinelx.auth.service;

import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sentinelx.auth.dto.*;
import com.sentinelx.auth.model.*;
import com.sentinelx.auth.repository.*;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;

    public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwt) {
        this.users = users; this.roles = roles; this.encoder = encoder;
        this.authenticationManager = authenticationManager; this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email))
            throw new IllegalArgumentException("An account with this email already exists");
        Role viewer = roles.findByName(RoleName.VIEWER)
                .orElseThrow(() -> new IllegalStateException("Default role is missing"));
        User user = users.save(new User(request.fullName().trim(), email,
                encoder.encode(request.password()), viewer));
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        return response(user);
    }

    private AuthResponse response(User user) {
        List<String> names = user.getRoles().stream()
                .map(role -> role.getName().name()).sorted().toList();
        return new AuthResponse(jwt.issue(user), "Bearer", jwt.lifetimeSeconds(),
                user.getId(), user.getFullName(), user.getEmail(), names);
    }
}