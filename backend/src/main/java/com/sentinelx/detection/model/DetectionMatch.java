package com.sentinelx.detection.model;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "detection_matches")
public class DetectionMatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rule_id", nullable = false)
    private DetectionRule rule;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "trigger_event_id", nullable = false)
    private Long triggerEventId;

    @Column(name = "dedup_key", nullable = false, unique = true, length = 64, columnDefinition = "char(64)")
    private String dedupKey;

    @Column(name = "subject_key", nullable = false, length = 160)
    private String subjectKey;

    @Column(name = "observed_count", nullable = false)
    private int observedCount;

    @Column(name = "window_started_at", nullable = false)
    private Instant windowStartedAt;

    @Column(name = "detected_at", insertable = false, updatable = false)
    private Instant detectedAt;

    @Column(nullable = false, length = 20)
    private String severity;

    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(nullable = false, length = 500)
    private String summary;

    protected DetectionMatch() {}

    public DetectionMatch(DetectionRule rule, Long applicationId, Long triggerEventId,
                          String dedupKey, String subjectKey, int observedCount,
                          Instant windowStartedAt, String severity, String summary) {
        this.rule = rule;
        this.applicationId = applicationId;
        this.triggerEventId = triggerEventId;
        this.dedupKey = dedupKey;
        this.subjectKey = subjectKey;
        this.observedCount = observedCount;
        this.windowStartedAt = windowStartedAt;
        this.severity = severity;
        this.summary = summary;
    }

    public Long getId() { return id; }
    public DetectionRule getRule() { return rule; }
    public Long getApplicationId() { return applicationId; }
    public Long getTriggerEventId() { return triggerEventId; }
    public String getSubjectKey() { return subjectKey; }
    public int getObservedCount() { return observedCount; }
    public Instant getWindowStartedAt() { return windowStartedAt; }
    public Instant getDetectedAt() { return detectedAt; }
    public String getSeverity() { return severity; }
    public String getStatus() { return status; }
    public String getSummary() { return summary; }

    public void updateStatus(String status) {
        this.status = status;
    }
}