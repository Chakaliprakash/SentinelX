package com.sentinelx.detection.dto;

import jakarta.validation.constraints.*;

public record DetectionRuleRequest(
        @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{2,79}") String ruleCode,
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{1,59}") String eventType,
        @Pattern(regexp = "^$|[A-Z][A-Z0-9_]{1,59}") String correlationEventType,
        @NotBlank @Pattern(regexp = "SOURCE_IP|ACTOR_ID") String matchField,
        @Min(1) @Max(100000) int thresholdCount,
        @Min(1) @Max(86400) int windowSeconds,
        @NotBlank @Pattern(regexp = "LOW|MEDIUM|HIGH|CRITICAL") String severity,
        boolean enabled
) {}
