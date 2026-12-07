package com.sentinelx.auth.dto;

import java.util.List;
import com.sentinelx.auth.model.User;

public record UserSummary(Long id, String fullName, String email,
                          String status, List<String> roles) {
    public static UserSummary from(User user) {
        List<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .sorted()
                .toList();
        return new UserSummary(user.getId(), user.getFullName(), user.getEmail(),
                user.getStatus(), roleNames);
    }
}
