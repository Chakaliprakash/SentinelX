package com.sentinelx.application.dto;

import java.time.Instant;

public record ApplicationCreatedResponse(
        Long id,
        String name,
        String status,
        Instant createdAt,
        String ingestionKey
) {}