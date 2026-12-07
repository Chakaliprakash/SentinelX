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
import com.sentinelx.incident.service.IncidentCorrelationService;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.repository.SecurityEventRepository;

@Service
public class DetectionEngine {
    private final DetectionRuleRepository rules;
    private final DetectionMatchRepository matches;
    private final SecurityEventRepository events;
    private final IncidentCorrelationService incidentCorrelation;

    public DetectionEngine(DetectionRuleRepository rules, DetectionMatchRepository matches,
                           SecurityEventRepository events,
                           IncidentCorrelationService incidentCorrelation) {
        this.rules = rules;
        this.matches = matches;
        this.events = events;
        this.incidentCorrelation = incidentCorrelation;
    }

    @Transactional
    public void evaluate(SecurityEvent event) {
        for (DetectionRule rule : rules.findAllByEnabledTrueAndEventTypeIgnoreCase(event.getEventType())) {
            evaluateRule(rule, event);
        }
    }

    private void evaluateRule(DetectionRule rule, SecurityEvent event) {
        boolean byIp = "SOURCE_IP".equals(rule.getMatchField());
        String value = byIp ? event.getSourceIp() : event.getActorId();
        if (value == null || value.isBlank()) return;

        String countedEventType = rule.getCorrelationEventType() == null
                ? rule.getEventType() : rule.getCorrelationEventType();
        Instant windowStart = event.getOccurredAt().minusSeconds(rule.getWindowSeconds());

        long count = byIp
                ? events.countByApplicationIdAndEventTypeAndSourceIpAndOccurredAtAfterAndOccurredAtLessThanEqual(
                        event.getApplicationId(), countedEventType, value, windowStart, event.getOccurredAt())
                : events.countByApplicationIdAndEventTypeAndActorIdAndOccurredAtAfterAndOccurredAtLessThanEqual(
                        event.getApplicationId(), countedEventType, value, windowStart, event.getOccurredAt());

        if (count < rule.getThresholdCount()) return;

        long bucket = Math.floorDiv(event.getOccurredAt().getEpochSecond(), rule.getWindowSeconds());
        String subjectKey = rule.getMatchField() + ":" + value;
        String dedupKey = hash(rule.getId() + "|" + event.getApplicationId()
                + "|" + subjectKey + "|" + bucket);
        if (matches.existsByDedupKey(dedupKey)) return;

        String summary = rule.getCorrelationEventType() == null
                ? count + " " + countedEventType.toLowerCase().replace('_', ' ')
                    + " events for " + subjectKey + " within " + rule.getWindowSeconds() + " seconds"
                : "A successful login followed " + count + " failed login attempts for "
                    + subjectKey + " within " + rule.getWindowSeconds() + " seconds";

        DetectionMatch saved = matches.save(new DetectionMatch(rule, event.getApplicationId(), event.getId(),
                dedupKey, subjectKey, (int) count, windowStart, rule.getSeverity(), summary));
        if (saved != null) {
            incidentCorrelation.attach(saved);
        }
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
