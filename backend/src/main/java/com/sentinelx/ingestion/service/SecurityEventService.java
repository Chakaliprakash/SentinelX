package com.sentinelx.ingestion.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.ingestion.dto.SecurityEventRequest;
import com.sentinelx.ingestion.event.SecurityEventRecordedEvent;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.repository.SecurityEventRepository;

@Service
public class SecurityEventService {
    private static final int MAX_METADATA_LENGTH = 8_192;
    private static final int MAX_IDEMPOTENCY_KEY_LENGTH = 100;
    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password", "passwd", "token", "accesstoken", "refreshtoken",
            "authorization", "cookie", "setcookie", "secret", "apikey",
            "credential", "credentials");

    private final SecurityEventRepository events;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher publisher;

    public SecurityEventService(SecurityEventRepository events, ObjectMapper objectMapper,
                                ApplicationEventPublisher publisher) {
        this.events = events;
        this.objectMapper = objectMapper;
        this.publisher = publisher;
    }

    @Transactional
    public SecurityEvent ingest(SecurityEventRequest request, Long applicationId) {
        return ingest(request, applicationId, null);
    }

    @Transactional
    public SecurityEvent ingest(SecurityEventRequest request, Long applicationId,
                                String idempotencyKey) {
        if (idempotencyKey != null && idempotencyKey.isBlank()) {
            idempotencyKey = null;
        }
        if (idempotencyKey != null && idempotencyKey.length() > MAX_IDEMPOTENCY_KEY_LENGTH) {
            throw new IllegalArgumentException("Idempotency-Key must be at most 100 characters");
        }
        if (idempotencyKey != null) {
            var existing = events.findByApplicationIdAndIdempotencyKey(applicationId, idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        if (request.occurredAt().isAfter(Instant.now().plusSeconds(60))) {
            throw new IllegalArgumentException("Event timestamp cannot be in the future");
        }

        Map<String, Object> metadata = validateMetadata(request.metadata());
        SecurityEvent saved = events.save(new SecurityEvent(
                applicationId,
                request.eventType().trim().toUpperCase(),
                clean(request.actorId()),
                clean(request.sourceIp()),
                clean(request.endpoint()),
                clean(request.httpMethod()),
                request.statusCode(),
                clean(request.sessionId()),
                request.occurredAt(),
                metadata,
                idempotencyKey
        ));
        publisher.publishEvent(new SecurityEventRecordedEvent(saved));
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<SecurityEvent> latest(int page, int size) {
        validatePage(page, size);
        return events.findAllByOrderByOccurredAtDesc(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "occurredAt")));
    }

    @Transactional(readOnly = true)
    public Page<SecurityEvent> byActor(String actorId, int page, int size) {
        validatePage(page, size);
        return events.findByActorIdOrderByOccurredAtDesc(actorId, PageRequest.of(page, size));
    }

    private Map<String, Object> validateMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) return Map.of();
        rejectSensitiveValues(metadata);
        try {
            String json = objectMapper.writeValueAsString(metadata);
            if (json.length() > MAX_METADATA_LENGTH) {
                throw new IllegalArgumentException("Event metadata exceeds 8 KB");
            }
            return metadata;
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Event metadata must be valid JSON");
        }
    }

    private void rejectSensitiveValues(Object value) {
        if (value instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String key = String.valueOf(entry.getKey()).toLowerCase().replaceAll("[^a-z]", "");
                if (SENSITIVE_KEYS.contains(key)) {
                    throw new IllegalArgumentException("Sensitive fields must not be included in event metadata");
                }
                rejectSensitiveValues(entry.getValue());
            }
        } else if (value instanceof List<?> list) {
            list.forEach(this::rejectSensitiveValues);
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }
    }
}
