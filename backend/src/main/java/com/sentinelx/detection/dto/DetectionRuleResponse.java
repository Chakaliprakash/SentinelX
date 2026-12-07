package com.sentinelx.detection.dto;

import com.sentinelx.detection.model.DetectionRule;

public record DetectionRuleResponse(
        Long id,
        String ruleCode,
        String name,
        String eventType,
        String correlationEventType,
        String matchField,
        int thresholdCount,
        int windowSeconds,
        String severity,
        boolean enabled
) {
    public static DetectionRuleResponse from(DetectionRule rule) {
        return new DetectionRuleResponse(rule.getId(), rule.getRuleCode(), rule.getName(),
                rule.getEventType(), rule.getCorrelationEventType(), rule.getMatchField(),
                rule.getThresholdCount(), rule.getWindowSeconds(), rule.getSeverity(),
                rule.isEnabled());
    }
}
