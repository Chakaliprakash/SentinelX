package com.sentinelx.behavior.model;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "behavior_profiles",
        uniqueConstraints = @UniqueConstraint(name = "uk_behavior_profile_actor",
                columnNames = {"application_id", "actor_id"}))
public class BehaviorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "actor_id", nullable = false, length = 120)
    private String actorId;

    @Column(name = "sample_count", nullable = false)
    private long sampleCount;

    @Column(name = "mean_requests", nullable = false)
    private double meanRequests;

    @Column(name = "sum_squared_deviations", nullable = false)
    private double sumSquaredDeviations;

    @Column(name = "current_bucket_start", nullable = false)
    private Instant currentBucketStart;

    @Column(name = "current_bucket_count", nullable = false)
    private int currentBucketCount;

    protected BehaviorProfile() {}

    public BehaviorProfile(Long applicationId, String actorId, Instant bucketStart) {
        this.applicationId = applicationId;
        this.actorId = actorId;
        this.currentBucketStart = bucketStart;
        this.currentBucketCount = 1;
    }

    public void recordInCurrentBucket() {
        currentBucketCount++;
    }

    public void startNextBucket(Instant bucketStart) {
        addCompletedSample(currentBucketCount);
        currentBucketStart = bucketStart;
        currentBucketCount = 1;
    }

    private void addCompletedSample(double value) {
        sampleCount++;
        double delta = value - meanRequests;
        meanRequests += delta / sampleCount;
        double deltaAfterUpdate = value - meanRequests;
        sumSquaredDeviations += delta * deltaAfterUpdate;
    }

    public Long getApplicationId() { return applicationId; }
    public String getActorId() { return actorId; }
    public long getSampleCount() { return sampleCount; }
    public double getMeanRequests() { return meanRequests; }
    public double getSumSquaredDeviations() { return sumSquaredDeviations; }
    public Instant getCurrentBucketStart() { return currentBucketStart; }
    public int getCurrentBucketCount() { return currentBucketCount; }

    public double getStandardDeviation() {
        return sampleCount < 2 ? 0 : Math.sqrt(sumSquaredDeviations / (sampleCount - 1));
    }
}
