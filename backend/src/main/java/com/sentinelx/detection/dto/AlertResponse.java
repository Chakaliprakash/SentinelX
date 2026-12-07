package com.sentinelx.detection.dto;

import java.time.Instant;

public record AlertResponse(
        Long id,
        String ruleCode,
        String ruleName,
        Long applicationId,
        Long triggerEventId,
        String subject,
        int observedCount,
        Instant windowStartedAt,
        Instant detectedAt,
        String severity,
        String status,
        String summary
) {}