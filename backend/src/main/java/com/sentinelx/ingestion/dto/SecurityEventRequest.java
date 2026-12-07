package com.sentinelx.ingestion.dto;

import java.time.Instant;
import java.util.Map;
import jakarta.validation.constraints.*;

public record SecurityEventRequest(
        @NotNull @Positive Long applicationId,
        @NotBlank @Size(max = 60) String eventType,
        @Size(max = 120) String actorId,
        @Size(max = 45) String sourceIp,
        @Size(max = 255) String endpoint,
        @Size(max = 10) String httpMethod,
        @Min(100) @Max(599) Integer statusCode,
        @Size(max = 120) String sessionId,
        @NotNull Instant occurredAt,
        Map<String, Object> metadata
) {}