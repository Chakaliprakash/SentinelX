package com.sentinelx.auth.controller;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.sentinelx.auth.model.User;

@RestController
@RequestMapping("/api/v1/auth")
public class CurrentUserController {
    @GetMapping("/me")
    public CurrentUserResponse currentUser(@AuthenticationPrincipal User user) {
        return new CurrentUserResponse(user.getId(), user.getFullName(), user.getEmail(),
                user.getRoles().stream().map(role -> role.getName().name()).sorted().toList());
    }

    public record CurrentUserResponse(Long id, String fullName, String email, List<String> roles) {}
}