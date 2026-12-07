package com.sentinelx.ingestion.model;

import java.time.Instant;
import java.util.Map;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "security_events", indexes = {
        @Index(name = "idx_event_actor_time", columnList = "actor_id, occurred_at"),
        @Index(name = "idx_event_type_time", columnList = "event_type, occurred_at"),
        @Index(name = "idx_event_ip_time", columnList = "source_ip, occurred_at"),
        @Index(name = "uk_security_event_idempotency", columnList = "application_id, idempotency_key", unique = true)
})
public class SecurityEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "event_type", nullable = false, length = 60)
    private String eventType;

    @Column(name = "actor_id", length = 120)
    private String actorId;

    @Column(name = "source_ip", length = 45)
    private String sourceIp;

    @Column(length = 255)
    private String endpoint;

    @Column(name = "http_method", length = 10)
    private String httpMethod;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "session_reference", length = 120)
    private String sessionReference;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "received_at", insertable = false, updatable = false)
    private Instant receivedAt;

    @Column(name = "idempotency_key", length = 100)
    private String idempotencyKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Object> metadata;

    protected SecurityEvent() {}

    public SecurityEvent(Long applicationId, String eventType, String actorId,
                         String sourceIp, String endpoint, String httpMethod,
                         Integer statusCode, String sessionReference,
                         Instant occurredAt, Map<String, Object> metadata) {
        this(applicationId, eventType, actorId, sourceIp, endpoint, httpMethod,
                statusCode, sessionReference, occurredAt, metadata, null);
    }

    public SecurityEvent(Long applicationId, String eventType, String actorId,
                         String sourceIp, String endpoint, String httpMethod,
                         Integer statusCode, String sessionReference,
                         Instant occurredAt, Map<String, Object> metadata,
                         String idempotencyKey) {
        this.applicationId = applicationId;
        this.eventType = eventType;
        this.actorId = actorId;
        this.sourceIp = sourceIp;
        this.endpoint = endpoint;
        this.httpMethod = httpMethod;
        this.statusCode = statusCode;
        this.sessionReference = sessionReference;
        this.occurredAt = occurredAt;
        this.metadata = metadata;
        this.idempotencyKey = idempotencyKey;
    }

    public Long getId() { return id; }
    public Long getApplicationId() { return applicationId; }
    public String getEventType() { return eventType; }
    public String getActorId() { return actorId; }
    public String getSourceIp() { return sourceIp; }
    public String getEndpoint() { return endpoint; }
    public String getHttpMethod() { return httpMethod; }
    public Integer getStatusCode() { return statusCode; }
    public String getSessionReference() { return sessionReference; }
    public Instant getOccurredAt() { return occurredAt; }
    public Instant getReceivedAt() { return receivedAt; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Map<String, Object> getMetadata() { return metadata; }
}
