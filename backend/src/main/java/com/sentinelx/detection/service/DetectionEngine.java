package com.sentinelx.detection.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.detection.model.DetectionMatch;
import com.sentinelx.detection.model.DetectionRule;
import com.sentinelx.detection.repository.DetectionMatchRepository;
import com.sentinelx.detection.repository.DetectionRuleRepository;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.repository.SecurityEventRepository;

@Service
public class DetectionEngine {
    private final DetectionRuleRepository rules;
    private final DetectionMatchRepository matches;
    private final SecurityEventRepository events;

    public DetectionEngine(DetectionRuleRepository rules, DetectionMatchRepository matches,
                           SecurityEventRepository events) {
        this.rules = rules;
        this.matches = matches;
        this.events = events;
    }

    @Transactional
    public void evaluate(SecurityEvent event) {
        for (DetectionRule rule : rules.findAllByEnabledTrueAndEventTypeIgnoreCase(event.getEventType())) {
            evaluateRule(rule, event);
        }
    }

    private void evaluateRule(DetectionRule rule, SecurityEvent event) {
        String value = "SOURCE_IP".equals(rule.getMatchField())
                ? event.getSourceIp() : event.getActorId();
        if (value == null || value.isBlank()) return;

        Instant windowStart = event.getOccurredAt().minusSeconds(rule.getWindowSeconds());
        long count = "SOURCE_IP".equals(rule.getMatchField())
                ? events.countByApplicationIdAndEventTypeAndSourceIpAndOccurredAtAfterAndOccurredAtLessThanEqual(
                        event.getApplicationId(), rule.getEventType(), value, windowStart, event.getOccurredAt())
                : events.countByApplicationIdAndEventTypeAndActorIdAndOccurredAtAfterAndOccurredAtLessThanEqual(
                        event.getApplicationId(), rule.getEventType(), value, windowStart, event.getOccurredAt());

        if (count < rule.getThresholdCount()) return;

        long bucket = Math.floorDiv(event.getOccurredAt().getEpochSecond(), rule.getWindowSeconds());
        String subjectKey = rule.getMatchField() + ":" + value;
        String dedupKey = hash(rule.getId() + "|" + event.getApplicationId()
                + "|" + subjectKey + "|" + bucket);
        if (matches.existsByDedupKey(dedupKey)) return;

        String summary = count + " " + rule.getEventType().toLowerCase().replace('_', ' ')
                + " events for " + subjectKey + " within " + rule.getWindowSeconds() + " seconds";

        matches.save(new DetectionMatch(rule, event.getApplicationId(), event.getId(),
                dedupKey, subjectKey, (int) count, windowStart, rule.getSeverity(), summary));
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}