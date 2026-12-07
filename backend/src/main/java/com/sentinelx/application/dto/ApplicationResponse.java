package com.sentinelx.application.dto;

import java.time.Instant;

public record ApplicationResponse(Long id, String name, String status, Instant createdAt) {}