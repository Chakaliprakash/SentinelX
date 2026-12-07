package com.sentinelx.detection.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.sentinelx.detection.model.DetectionRule;
import com.sentinelx.detection.repository.DetectionMatchRepository;
import com.sentinelx.detection.repository.DetectionRuleRepository;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.repository.SecurityEventRepository;

class DetectionEngineTest {
    private DetectionRuleRepository rules;
    private DetectionMatchRepository matches;
    private SecurityEventRepository events;
    private DetectionEngine engine;
    private DetectionRule rule;
    private SecurityEvent event;

    @BeforeEach
    void setUp() {
        rules = mock(DetectionRuleRepository.class);
        matches = mock(DetectionMatchRepository.class);
        events = mock(SecurityEventRepository.class);
        engine = new DetectionEngine(rules, matches, events);

        rule = mock(DetectionRule.class);
        when(rule.getId()).thenReturn(1L);
        when(rule.getEventType()).thenReturn("LOGIN_FAILED");
        when(rule.getMatchField()).thenReturn("SOURCE_IP");
        when(rule.getWindowSeconds()).thenReturn(300);
        when(rule.getThresholdCount()).thenReturn(5);
        when(rule.getSeverity()).thenReturn("HIGH");

        event = mock(SecurityEvent.class);
        when(event.getId()).thenReturn(90L);
        when(event.getApplicationId()).thenReturn(12L);
        when(event.getEventType()).thenReturn("LOGIN_FAILED");
        when(event.getSourceIp()).thenReturn("192.0.2.20");
        when(event.getOccurredAt()).thenReturn(Instant.parse("2026-12-07T10:05:00Z"));
        when(rules.findAllByEnabledTrueAndEventTypeIgnoreCase("LOGIN_FAILED"))
                .thenReturn(List.of(rule));
    }

    @Test
    void createsAlertWhenFailedLoginThresholdIsReached() {
        when(events.countByApplicationIdAndEventTypeAndSourceIpAndOccurredAtAfterAndOccurredAtLessThanEqual(
                12L, "LOGIN_FAILED", "192.0.2.20",
                Instant.parse("2026-12-07T10:00:00Z"), Instant.parse("2026-12-07T10:05:00Z")))
                .thenReturn(5L);
        when(matches.existsByDedupKey(any())).thenReturn(false);

        engine.evaluate(event);

        verify(matches).save(any());
    }

    @Test
    void doesNotCreateAlertBelowTheThreshold() {
        when(events.countByApplicationIdAndEventTypeAndSourceIpAndOccurredAtAfterAndOccurredAtLessThanEqual(
                any(), any(), any(), any(), any())).thenReturn(4L);

        engine.evaluate(event);

        verify(matches, never()).save(any());
    }
}