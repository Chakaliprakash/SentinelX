package com.sentinelx.detection.model;

import jakarta.persistence.*;

@Entity
@Table(name = "detection_rules")
public class DetectionRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_code", nullable = false, unique = true, length = 80)
    private String ruleCode;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "event_type", nullable = false, length = 60)
    private String eventType;

    @Column(name = "correlation_event_type", length = 60)
    private String correlationEventType;

    @Column(name = "match_field", nullable = false, length = 20)
    private String matchField;

    @Column(name = "threshold_count", nullable = false)
    private int thresholdCount;

    @Column(name = "window_seconds", nullable = false)
    private int windowSeconds;

    @Column(nullable = false, length = 20)
    private String severity;

    @Column(nullable = false)
    private boolean enabled;

    protected DetectionRule() {}

    public DetectionRule(String ruleCode, String name, String eventType,
                         String correlationEventType, String matchField,
                         int thresholdCount, int windowSeconds,
                         String severity, boolean enabled) {
        this.ruleCode = ruleCode;
        this.name = name;
        this.eventType = eventType;
        this.correlationEventType = correlationEventType;
        this.matchField = matchField;
        this.thresholdCount = thresholdCount;
        this.windowSeconds = windowSeconds;
        this.severity = severity;
        this.enabled = enabled;
    }

    public void update(String ruleCode, String name, String eventType,
                       String correlationEventType, String matchField,
                       int thresholdCount, int windowSeconds,
                       String severity, boolean enabled) {
        this.ruleCode = ruleCode;
        this.name = name;
        this.eventType = eventType;
        this.correlationEventType = correlationEventType;
        this.matchField = matchField;
        this.thresholdCount = thresholdCount;
        this.windowSeconds = windowSeconds;
        this.severity = severity;
        this.enabled = enabled;
    }

    public Long getId() { return id; }
    public String getRuleCode() { return ruleCode; }
    public String getName() { return name; }
    public String getEventType() { return eventType; }
    public String getCorrelationEventType() { return correlationEventType; }
    public String getMatchField() { return matchField; }
    public int getThresholdCount() { return thresholdCount; }
    public int getWindowSeconds() { return windowSeconds; }
    public String getSeverity() { return severity; }
    public boolean isEnabled() { return enabled; }
}
