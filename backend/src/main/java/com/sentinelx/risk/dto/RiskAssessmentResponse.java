package com.sentinelx.risk.dto;

import java.time.Instant;
import java.util.List;

public record RiskAssessmentResponse(
        Long applicationId,
        String actorId,
        int score,
        String level,
        Instant assessedAt,
        List<RiskFactor> factors,
        String explanation
) {
    public record RiskFactor(String name, int value, double weight, double contribution,
                             String evidence) {}
}
