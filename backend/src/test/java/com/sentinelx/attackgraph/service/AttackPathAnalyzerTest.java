package com.sentinelx.attackgraph.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sentinelx.ingestion.model.SecurityEvent;

class AttackPathAnalyzerTest {
    private final AttackPathAnalyzer analyzer = new AttackPathAnalyzer();

    @Test
    void findsShortestObservedPathThroughSessionToEndpoint() {
        SecurityEvent event = new SecurityEvent(4L, "API_REQUEST", "actor-9",
                "192.0.2.20", "/admin/reports", "GET", 200,
                "opaque-session-ref", Instant.parse("2026-12-07T10:00:00Z"), null);

        var result = analyzer.analyze(4L, "actor-9", "GET /admin/reports", List.of(event));

        assertEquals(List.of("actor:actor-9", "session:opaque-session-ref",
                "endpoint:GET /admin/reports"), result.shortestPath());
        assertEquals(3, result.edges().size());
    }

    @Test
    void returnsEmptyPathForAnEndpointNotPresentInEventHistory() {
        SecurityEvent event = new SecurityEvent(4L, "API_REQUEST", "actor-9",
                "192.0.2.20", "/profile", "GET", 200,
                null, Instant.parse("2026-12-07T10:00:00Z"), null);

        var result = analyzer.analyze(4L, "actor-9", "GET /admin", List.of(event));

        assertTrue(result.shortestPath().isEmpty());
    }

    @Test
    void defaultsToLatestObservedEndpointWhenTargetIsNotSpecified() {
        SecurityEvent first = new SecurityEvent(4L, "API_REQUEST", "actor-9",
                null, "/profile", "GET", 200, null,
                Instant.parse("2026-12-07T10:00:00Z"), null);
        SecurityEvent latest = new SecurityEvent(4L, "API_REQUEST", "actor-9",
                null, "/settings", "POST", 204, null,
                Instant.parse("2026-12-07T10:01:00Z"), null);

        var result = analyzer.analyze(4L, "actor-9", null, List.of(first, latest));

        assertEquals("endpoint:POST /settings", result.shortestPath().getLast());
    }
}
