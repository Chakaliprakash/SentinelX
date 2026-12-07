package com.sentinelx.behavior.dto;

import java.time.Instant;
import com.sentinelx.behavior.model.BehaviorAnomaly;

public record BehaviorAnomalyResponse(
        Long id,
        Long applicationId,
        String actorId,
        Instant bucketStart,
        Instant detectedAt,
        int observedRequests,
        long baselineSamples,
        double baselineAverage,
        double baselineStandardDeviation,
        double zScore,
        String severity,
        String explanation
) {
    public static BehaviorAnomalyResponse from(BehaviorAnomaly anomaly) {
        String explanation = String.format(
                "Observed %d requests in one minute; baseline average %.2f across %d completed minutes (z-score %.2f).",
                anomaly.getObservedCount(), anomaly.getBaselineMean(),
                anomaly.getBaselineSamples(), anomaly.getZScore());

        return new BehaviorAnomalyResponse(
                anomaly.getId(), anomaly.getApplicationId(), anomaly.getActorId(),
                anomaly.getBucketStart(), anomaly.getDetectedAt(),
                anomaly.getObservedCount(), anomaly.getBaselineSamples(),
                anomaly.getBaselineMean(), anomaly.getBaselineStddev(),
                anomaly.getZScore(), anomaly.getSeverity(), explanation);
    }
}
