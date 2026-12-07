package com.sentinelx.auth.dto;

import java.util.List;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds,
                           Long userId, String fullName, String email, List<String> roles) {}