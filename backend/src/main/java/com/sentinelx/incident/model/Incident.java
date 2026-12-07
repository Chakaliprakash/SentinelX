package com.sentinelx.incident.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import com.sentinelx.detection.model.DetectionMatch;

@Entity
@Table(name = "incidents", indexes = {
        @Index(name = "idx_incident_app_last_seen", columnList = "application_id,last_seen")
})
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "subject_key", nullable = false, length = 160)
    private String subjectKey;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 20)
    private String severity;

    @Column(nullable = false, length = 24)
    private String status = "OPEN";

    @Column(name = "first_seen", nullable = false)
    private Instant firstSeen;

    @Column(name = "last_seen", nullable = false)
    private Instant lastSeen;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @ManyToMany
    @JoinTable(name = "incident_detection_matches",
            joinColumns = @JoinColumn(name = "incident_id"),
            inverseJoinColumns = @JoinColumn(name = "detection_match_id"),
            uniqueConstraints = @UniqueConstraint(name = "uk_incident_detection_match",
                    columnNames = {"incident_id", "detection_match_id"}))
    private Set<DetectionMatch> detections = new HashSet<>();

    protected Incident() {}

    public Incident(DetectionMatch match) {
        this.applicationId = match.getApplicationId();
        this.subjectKey = match.getSubjectKey();
        this.title = "Suspicious activity for " + match.getSubjectKey();
        this.severity = match.getSeverity();
        this.firstSeen = match.getWindowStartedAt();
        this.lastSeen = Instant.now();
        this.detections.add(match);
    }

    public void addDetection(DetectionMatch match) {
        detections.add(match);
        lastSeen = Instant.now();
        if (severityRank(match.getSeverity()) > severityRank(severity)) {
            severity = match.getSeverity();
        }
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    private int severityRank(String value) {
        return switch (value == null ? "" : value.toUpperCase()) {
            case "CRITICAL" -> 4;
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            case "LOW" -> 1;
            default -> 0;
        };
    }

    public Long getId() { return id; }
    public Long getApplicationId() { return applicationId; }
    public String getSubjectKey() { return subjectKey; }
    public String getTitle() { return title; }
    public String getSeverity() { return severity; }
    public String getStatus() { return status; }
    public Instant getFirstSeen() { return firstSeen; }
    public Instant getLastSeen() { return lastSeen; }
    public Set<DetectionMatch> getDetections() { return Set.copyOf(detections); }
}
