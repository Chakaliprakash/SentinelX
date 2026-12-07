package com.sentinelx.response.model;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "response_requests", indexes = {
        @Index(name = "idx_response_status_created", columnList = "status,created_at")
})
public class ResponseRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "incident_id", nullable = false)
    private Long incidentId;
    @Column(name = "action_type", nullable = false, length = 40)
    private String actionType;
    @Column(name = "target_reference", nullable = false, length = 160)
    private String targetReference;
    @Column(nullable = false, length = 500)
    private String justification;
    @Column(nullable = false, length = 20)
    private String status = "PENDING";
    @Column(name = "requested_by", nullable = false, length = 190)
    private String requestedBy;
    @Column(name = "reviewed_by", length = 190)
    private String reviewedBy;
    @Column(name = "review_note", length = 500)
    private String reviewNote;
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    protected ResponseRequest() {}

    public ResponseRequest(Long incidentId, String actionType, String targetReference,
                           String justification, String requestedBy) {
        this.incidentId = incidentId;
        this.actionType = actionType;
        this.targetReference = targetReference;
        this.justification = justification;
        this.requestedBy = requestedBy;
    }

    public void review(String decision, String reviewer, String note) {
        if (requestedBy.equalsIgnoreCase(reviewer)) {
            throw new IllegalArgumentException(
                    "The requester cannot approve or reject their own response request");
        }
        if (!"PENDING".equals(status)) {
            throw new IllegalArgumentException("Only pending response requests can be reviewed");
        }
        status = decision;
        reviewedBy = reviewer;
        reviewNote = note;
        reviewedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getIncidentId() { return incidentId; }
    public String getActionType() { return actionType; }
    public String getTargetReference() { return targetReference; }
    public String getJustification() { return justification; }
    public String getStatus() { return status; }
    public String getRequestedBy() { return requestedBy; }
    public String getReviewedBy() { return reviewedBy; }
    public String getReviewNote() { return reviewNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReviewedAt() { return reviewedAt; }
}
