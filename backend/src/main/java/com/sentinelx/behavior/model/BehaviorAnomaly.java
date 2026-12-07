package com.sentinelx.behavior.model;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "behavior_anomalies",
        uniqueConstraints = @UniqueConstraint(name = "uk_behavior_anomaly_bucket",
                columnNames = {"application_id", "actor_id", "bucket_start"}))
public class BehaviorAnomaly {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "actor_id", nullable = false, length = 120)
    private String actorId;

    @Column(name = "bucket_start", nullable = false)
    private Instant bucketStart;

    @Column(name = "observed_count", nullable = false)
    private int observedCount;

    @Column(name = "baseline_samples", nullable = false)
    private long baselineSamples;

    @Column(name = "baseline_mean", nullable = false)
    private double baselineMean;

    @Column(name = "baseline_stddev", nullable = false)
    private double baselineStddev;

    @Column(name = "z_score", nullable = false)
    private double zScore;

    @Column(name = "detected_at", insertable = false, updatable = false)
    private Instant detectedAt;

    @Column(nullable = false, length = 20)
    private String severity;

    protected BehaviorAnomaly() {}

    public BehaviorAnomaly(Long applicationId, String actorId, Instant bucketStart,
                           int observedCount, long baselineSamples, double baselineMean,
                           double baselineStddev, double zScore) {
        this.applicationId = applicationId;
        this.actorId = actorId;
        this.bucketStart = bucketStart;
        this.observedCount = observedCount;
        this.baselineSamples = baselineSamples;
        this.baselineMean = baselineMean;
        this.baselineStddev = baselineStddev;
        this.zScore = zScore;
        this.severity = zScore >= 5.0 ? "CRITICAL" : "HIGH";
    }

    public Long getId() { return id; }
    public Long getApplicationId() { return applicationId; }
    public String getActorId() { return actorId; }
    public Instant getBucketStart() { return bucketStart; }
    public int getObservedCount() { return observedCount; }
    public long getBaselineSamples() { return baselineSamples; }
    public double getBaselineMean() { return baselineMean; }
    public double getBaselineStddev() { return baselineStddev; }
    public double getZScore() { return zScore; }
    public Instant getDetectedAt() { return detectedAt; }
    public String getSeverity() { return severity; }
}
