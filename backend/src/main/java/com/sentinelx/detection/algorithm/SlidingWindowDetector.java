package com.sentinelx.detection.algorithm;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tracks event frequency per key over a rolling time window.
 * The map is intentionally local to one application instance; shared deployments
 * should move this state to Redis.
 */
public class SlidingWindowDetector {
    private final int threshold;
    private final Duration window;
    private final ConcurrentMap<String, Deque<Instant>> activity = new ConcurrentHashMap<>();

    public SlidingWindowDetector(int threshold, Duration window) {
        if (threshold < 1 || window.isZero() || window.isNegative()) {
            throw new IllegalArgumentException("Threshold and window must be positive");
        }
        this.threshold = threshold;
        this.window = window;
    }

    public boolean record(String key, Instant occurredAt) {
        if (key == null || key.isBlank() || occurredAt == null) {
            throw new IllegalArgumentException("Activity key and timestamp are required");
        }

        Deque<Instant> timestamps = activity.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (timestamps) {
            Instant cutoff = occurredAt.minus(window);
            while (!timestamps.isEmpty() && !timestamps.peekFirst().isAfter(cutoff)) {
                timestamps.removeFirst();
            }
            timestamps.addLast(occurredAt);
            return timestamps.size() > threshold;
        }
    }

    public int currentCount(String key) {
        Deque<Instant> timestamps = activity.get(key);
        if (timestamps == null) return 0;
        synchronized (timestamps) {
            return timestamps.size();
        }
    }
}