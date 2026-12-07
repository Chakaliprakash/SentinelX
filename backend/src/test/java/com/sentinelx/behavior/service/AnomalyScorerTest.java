package com.sentinelx.behavior.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AnomalyScorerTest {
    private final AnomalyScorer scorer = new AnomalyScorer();

    @Test
    void flagsRequestVolumeFarAboveTheActorBaseline() {
        var result = scorer.score(30, 4.0, 2.0, 12);

        assertTrue(result.isPresent());
        assertEquals(4.0, result.get().zScore(), 0.001);
    }

    @Test
    void waitsUntilEnoughCompletedSamplesExist() {
        assertTrue(scorer.score(19, 4.0, 1.0, 20).isEmpty());
    }

    @Test
    void skipsProfilesWithNoVariation() {
        assertTrue(scorer.score(25, 4.0, 0.0, 100).isEmpty());
    }

    @Test
    void ignoresTrafficBelowTheAnomalyThreshold() {
        assertTrue(scorer.score(25, 4.0, 2.0, 9).isEmpty());
    }
}
