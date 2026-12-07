package com.sentinelx.behavior.service;

import java.util.Optional;

import org.springframework.stereotype.Component;

@Component
public class AnomalyScorer {
    public static final long MINIMUM_SAMPLES = 20;
    public static final double ALERT_Z_SCORE = 3.0;

    public Optional<Score> score(long samples, double mean, double standardDeviation,
                                 int observedCount) {
        if (samples < MINIMUM_SAMPLES || standardDeviation <= 0 || observedCount < 1) {
            return Optional.empty();
        }

        double zScore = (observedCount - mean) / standardDeviation;
        if (zScore < ALERT_Z_SCORE) {
            return Optional.empty();
        }

        return Optional.of(new Score(zScore));
    }

    public record Score(double zScore) {}
}
