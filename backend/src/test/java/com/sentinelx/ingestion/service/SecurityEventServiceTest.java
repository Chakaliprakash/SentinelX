package com.sentinelx.ingestion.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.sentinelx.ingestion.dto.SecurityEventRequest;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.repository.SecurityEventRepository;

class SecurityEventServiceTest {
    private SecurityEventRepository events;
    private SecurityEventService service;

    @BeforeEach
    void setUp() {
        events = mock(SecurityEventRepository.class);
        service = new SecurityEventService(events, new ObjectMapper());
    }

    @Test
    void usesApplicationIdFromAuthenticatedKeyContext() {
        when(events.save(any(SecurityEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        SecurityEvent saved = service.ingest(request(Map.of("client", "web")), 42L);
        assertThat(saved.getApplicationId()).isEqualTo(42L);
        assertThat(saved.getEventType()).isEqualTo("LOGIN_FAILED");
    }

    @Test
    void rejectsSensitiveMetadataBeforeSaving() {
        SecurityEventRequest request = request(Map.of(
                "client", "web", "nested", Map.of("access_token", "must-not-be-stored")));
        assertThatThrownBy(() -> service.ingest(request, 42L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sensitive fields");
        verifyNoInteractions(events);
    }

    @Test
    void rejectsEventsWithFutureTimestamps() {
        SecurityEventRequest request = new SecurityEventRequest(
                "LOGIN_FAILED", "user-1", "192.0.2.5", "/login", "POST",
                401, "session-reference", Instant.now().plusSeconds(600), Map.of());
        assertThatThrownBy(() -> service.ingest(request, 42L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("future");
        verifyNoInteractions(events);
    }

    private SecurityEventRequest request(Map<String, Object> metadata) {
        return new SecurityEventRequest("login_failed", "user-1", "192.0.2.5",
                "/login", "POST", 401, "session-reference", Instant.now(), metadata);
    }
}