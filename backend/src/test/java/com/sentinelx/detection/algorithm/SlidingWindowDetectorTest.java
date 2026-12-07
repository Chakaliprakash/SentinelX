package com.sentinelx.detection.algorithm;

import static org.assertj.core.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class SlidingWindowDetectorTest {

    @Test
    void flagsActivityOnlyAfterThresholdIsExceeded() {
        SlidingWindowDetector detector = new SlidingWindowDetector(3, Duration.ofMinutes(1));
        Instant start = Instant.parse("2026-12-07T10:00:00Z");

        assertThat(detector.record("user-7", start)).isFalse();
        assertThat(detector.record("user-7", start.plusSeconds(5))).isFalse();
        assertThat(detector.record("user-7", start.plusSeconds(10))).isFalse();
        assertThat(detector.record("user-7", start.plusSeconds(15))).isTrue();
    }

    @Test
    void removesEventsOutsideTheRollingWindow() {
        SlidingWindowDetector detector = new SlidingWindowDetector(2, Duration.ofSeconds(30));
        Instant start = Instant.parse("2026-12-07T10:00:00Z");

        detector.record("user-9", start);
        detector.record("user-9", start.plusSeconds(5));

        assertThat(detector.record("user-9", start.plusSeconds(31))).isFalse();
        assertThat(detector.currentCount("user-9")).isEqualTo(2);
    }

    @Test
    void rejectsInvalidConfiguration() {
        assertThatThrownBy(() -> new SlidingWindowDetector(0, Duration.ofSeconds(10)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}