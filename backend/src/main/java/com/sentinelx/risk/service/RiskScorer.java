package com.sentinelx.risk.service;

import java.util.List;
import org.springframework.stereotype.Component;

import com.sentinelx.risk.dto.RiskAssessmentResponse.RiskFactor;

@Component
public class RiskScorer {
    public Assessment score(double behaviorZScore, String alertSeverity,
                            long failedLogins, long recentRequests) {
        int behavior = clamp((int) Math.round(Math.max(0, behaviorZScore) * 15));
        int alert = severityValue(alertSeverity);
        int failures = clamp((int) Math.min(100, failedLogins * 20));
        int requestRate = clamp((int) Math.min(100, recentRequests * 4));

        List<RiskFactor> factors = List.of(
                factor("Behaviour deviation", behavior, 0.30,
                        "Current request volume compared with the actor baseline"),
                factor("Detection severity", alert, 0.30,
                        alertSeverity == null ? "No matching open or acknowledged alert" :
                                "Latest actor alert severity: " + alertSeverity),
                factor("Failed logins", failures, 0.25,
                        failedLogins + " failed login events in the last 15 minutes"),
                factor("Request volume", requestRate, 0.15,
                        recentRequests + " requests in the last 5 minutes")
        );

        int total = (int) Math.round(factors.stream()
                .mapToDouble(RiskFactor::contribution).sum());
        return new Assessment(total, level(total), factors);
    }

    private RiskFactor factor(String name, int value, double weight, String evidence) {
        return new RiskFactor(name, value, weight, value * weight, evidence);
    }

    private int severityValue(String severity) {
        if (severity == null) return 0;
        return switch (severity.toUpperCase()) {
            case "CRITICAL" -> 100;
            case "HIGH" -> 75;
            case "MEDIUM" -> 50;
            case "LOW" -> 25;
            default -> 0;
        };
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private String level(int score) {
        if (score >= 85) return "CRITICAL";
        if (score >= 65) return "HIGH";
        if (score >= 35) return "MEDIUM";
        return "LOW";
    }

    public record Assessment(int score, String level, List<RiskFactor> factors) {}
}
