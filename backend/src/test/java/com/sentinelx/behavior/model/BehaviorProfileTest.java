package com.sentinelx.behavior.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class BehaviorProfileTest {
    @Test
    void learnsMeanAndStandardDeviationFromCompletedMinuteSamples() {
        BehaviorProfile profile = new BehaviorProfile(
                7L, "actor-17", Instant.parse("2026-12-07T10:00:00Z"));

        addRequests(profile, 3);
        profile.startNextBucket(Instant.parse("2026-12-07T10:01:00Z"));

        addRequests(profile, 7);
        profile.startNextBucket(Instant.parse("2026-12-07T10:02:00Z"));

        addRequests(profile, 11);
        profile.startNextBucket(Instant.parse("2026-12-07T10:03:00Z"));

        assertEquals(3, profile.getSampleCount());
        assertEquals(8.0, profile.getMeanRequests(), 0.001);
        assertEquals(4.0, profile.getStandardDeviation(), 0.001);
    }

    private void addRequests(BehaviorProfile profile, int additionalRequests) {
        for (int i = 0; i < additionalRequests; i++) {
            profile.recordInCurrentBucket();
        }
    }
}
