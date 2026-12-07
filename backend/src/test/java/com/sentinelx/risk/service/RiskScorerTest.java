package com.sentinelx.risk.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RiskScorerTest {
    private final RiskScorer scorer = new RiskScorer();

    @Test
    void combinesEvidenceUsingDocumentedWeights() {
        var result = scorer.score(4.0, "HIGH", 3, 10);

        assertEquals(62, result.score());
        assertEquals("MEDIUM", result.level());
        assertEquals(4, result.factors().size());
    }

    @Test
    void returnsLowRiskWhenNoSignalsExist() {
        var result = scorer.score(0, null, 0, 0);

        assertEquals(0, result.score());
        assertEquals("LOW", result.level());
    }

    @Test
    void capsEveryInputAtOneHundred() {
        var result = scorer.score(50, "CRITICAL", 100, 1000);

        assertEquals(100, result.score());
        assertEquals("CRITICAL", result.level());
    }
}
