package com.sentinelx.behavior.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.behavior.model.BehaviorAnomaly;
import com.sentinelx.behavior.model.BehaviorProfile;
import com.sentinelx.behavior.repository.BehaviorAnomalyRepository;
import com.sentinelx.behavior.repository.BehaviorProfileRepository;
import com.sentinelx.ingestion.model.SecurityEvent;

@Service
public class BehaviorProfileService {
    private static final long BUCKET_SECONDS = 60;

    private final BehaviorProfileRepository profiles;
    private final BehaviorAnomalyRepository anomalies;
    private final AnomalyScorer scorer;

    public BehaviorProfileService(BehaviorProfileRepository profiles,
                                  BehaviorAnomalyRepository anomalies,
                                  AnomalyScorer scorer) {
        this.profiles = profiles;
        this.anomalies = anomalies;
        this.scorer = scorer;
    }

    @Transactional
    public void observe(SecurityEvent event) {
        if (!isRequestEvent(event.getEventType())
                || event.getActorId() == null || event.getActorId().isBlank()) {
            return;
        }

        Instant bucketStart = bucketStart(event.getOccurredAt());
        Optional<BehaviorProfile> existing = profiles.findForUpdate(
                event.getApplicationId(), event.getActorId());

        BehaviorProfile profile;
        if (existing.isEmpty()) {
            profile = profiles.save(new BehaviorProfile(
                    event.getApplicationId(), event.getActorId(), bucketStart));
            return;
        }

        profile = existing.get();
        if (bucketStart.isBefore(profile.getCurrentBucketStart())) {
            return;
        }

        if (bucketStart.isAfter(profile.getCurrentBucketStart())) {
            profile.startNextBucket(bucketStart);
        } else {
            profile.recordInCurrentBucket();
        }

        Optional<AnomalyScorer.Score> score = scorer.score(
                profile.getSampleCount(),
                profile.getMeanRequests(),
                profile.getStandardDeviation(),
                profile.getCurrentBucketCount());

        if (score.isEmpty() || anomalies.existsByApplicationIdAndActorIdAndBucketStart(
                event.getApplicationId(), event.getActorId(), bucketStart)) {
            return;
        }

        anomalies.save(new BehaviorAnomaly(
                event.getApplicationId(),
                event.getActorId(),
                bucketStart,
                profile.getCurrentBucketCount(),
                profile.getSampleCount(),
                profile.getMeanRequests(),
                profile.getStandardDeviation(),
                score.get().zScore()));
    }

    private boolean isRequestEvent(String eventType) {
        return "API_REQUEST".equalsIgnoreCase(eventType)
                || "HTTP_REQUEST".equalsIgnoreCase(eventType);
    }

    private Instant bucketStart(Instant occurredAt) {
        long bucket = Math.floorDiv(occurredAt.getEpochSecond(), BUCKET_SECONDS);
        return Instant.ofEpochSecond(bucket * BUCKET_SECONDS);
    }
}
