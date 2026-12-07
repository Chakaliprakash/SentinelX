package com.sentinelx.risk.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.behavior.model.BehaviorAnomaly;
import com.sentinelx.behavior.repository.BehaviorAnomalyRepository;
import com.sentinelx.detection.model.DetectionMatch;
import com.sentinelx.detection.repository.DetectionMatchRepository;
import com.sentinelx.ingestion.repository.SecurityEventRepository;
import com.sentinelx.risk.dto.RiskAssessmentResponse;

@Service
public class RiskAssessmentService {
    private static final long FAILURE_WINDOW_SECONDS = 15 * 60;
    private static final long REQUEST_WINDOW_SECONDS = 5 * 60;

    private final SecurityEventRepository events;
    private final BehaviorAnomalyRepository anomalies;
    private final DetectionMatchRepository matches;
    private final RiskScorer scorer;

    public RiskAssessmentService(SecurityEventRepository events,
                                 BehaviorAnomalyRepository anomalies,
                                 DetectionMatchRepository matches,
                                 RiskScorer scorer) {
        this.events = events;
        this.anomalies = anomalies;
        this.matches = matches;
        this.scorer = scorer;
    }

    @Transactional(readOnly = true)
    public RiskAssessmentResponse assess(Long applicationId, String actorId) {
        if (applicationId == null || applicationId < 1) {
            throw new IllegalArgumentException("applicationId must be positive");
        }
        if (actorId == null || actorId.isBlank() || actorId.length() > 120) {
            throw new IllegalArgumentException("actorId is required and must be at most 120 characters");
        }

        Instant now = Instant.now();
        long failedLogins = events
                .countByApplicationIdAndEventTypeAndActorIdAndOccurredAtAfterAndOccurredAtLessThanEqual(
                        applicationId, "LOGIN_FAILED", actorId,
                        now.minusSeconds(FAILURE_WINDOW_SECONDS), now);
        long apiRequests = events
                .countByApplicationIdAndEventTypeAndActorIdAndOccurredAtAfterAndOccurredAtLessThanEqual(
                        applicationId, "API_REQUEST", actorId,
                        now.minusSeconds(REQUEST_WINDOW_SECONDS), now);
        long httpRequests = events
                .countByApplicationIdAndEventTypeAndActorIdAndOccurredAtAfterAndOccurredAtLessThanEqual(
                        applicationId, "HTTP_REQUEST", actorId,
                        now.minusSeconds(REQUEST_WINDOW_SECONDS), now);

        double zScore = anomalies
                .findFirstByApplicationIdAndActorIdOrderByDetectedAtDesc(applicationId, actorId)
                .map(BehaviorAnomaly::getZScore)
                .orElse(0.0);

        String subjectKey = "ACTOR_ID:" + actorId;
        String severity = matches
                .findFirstByApplicationIdAndSubjectKeyAndStatusInOrderByDetectedAtDesc(
                        applicationId, subjectKey, List.of("OPEN", "ACKNOWLEDGED"))
                .map(DetectionMatch::getSeverity)
                .orElse(null);

        RiskScorer.Assessment assessment = scorer.score(
                zScore, severity, failedLogins, apiRequests + httpRequests);

        String explanation = "Score combines behaviour deviation (30%), alert severity (30%), "
                + "failed logins (25%) and recent request volume (15%). It is a triage aid, "
                + "not a verdict that an actor is malicious.";

        return new RiskAssessmentResponse(applicationId, actorId, assessment.score(),
                assessment.level(), now, assessment.factors(), explanation);
    }
}
