package com.sentinelx.ingestion.service;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.ingestion.dto.SecurityEventRequest;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.repository.SecurityEventRepository;

@Service
public class SecurityEventService {
    private static final int MAX_METADATA_LENGTH = 8_192;

    private final SecurityEventRepository events;
    private final ObjectMapper objectMapper;

    public SecurityEventService(SecurityEventRepository events, ObjectMapper objectMapper) {
        this.events = events;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SecurityEvent ingest(SecurityEventRequest request) {
        if (request.occurredAt().isAfter(Instant.now().plusSeconds(60))) {
            throw new IllegalArgumentException("Event timestamp cannot be in the future");
        }

        String metadata = serializeMetadata(request.metadata());
        return events.save(new SecurityEvent(
                request.applicationId(),
                request.eventType().trim().toUpperCase(),
                clean(request.actorId()),
                clean(request.sourceIp()),
                clean(request.endpoint()),
                clean(request.httpMethod()),
                request.statusCode(),
                clean(request.sessionId()),
                request.occurredAt(),
                metadata
        ));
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
        return events.findByActorIdOrderByOccurredAtDesc(actorId,
                PageRequest.of(page, size));
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) return "{}";
        try {
            String json = objectMapper.writeValueAsString(metadata);
            if (json.length() > MAX_METADATA_LENGTH) {
                throw new IllegalArgumentException("Event metadata exceeds 8 KB");
            }
            return json;
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Event metadata must be valid JSON");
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