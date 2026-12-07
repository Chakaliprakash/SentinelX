package com.sentinelx.ingestion.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import com.sentinelx.ingestion.dto.SecurityEventRequest;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.repository.SecurityEventRepository;

class SecurityEventServiceTest {
    private SecurityEventRepository events;
    private ApplicationEventPublisher publisher;
    private SecurityEventService service;

    @BeforeEach
    void setUp() {
        events = mock(SecurityEventRepository.class);
        publisher = mock(ApplicationEventPublisher.class);
        service = new SecurityEventService(events, new ObjectMapper(), publisher);
    }

    @Test
    void usesApplicationIdFromAuthenticatedKeyContext() {
        when(events.save(any(SecurityEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        SecurityEvent saved = service.ingest(request(Map.of("client", "web")), 42L);

        assertThat(saved.getApplicationId()).isEqualTo(42L);
        assertThat(saved.getEventType()).isEqualTo("LOGIN_FAILED");
        assertThat(saved.getMetadata()).containsEntry("client", "web");
        verify(publisher).publishEvent(any(Object.class));
    }

    @Test
    void returnsTheExistingEventWhenTheSameIdempotencyKeyIsReplayed() {
        SecurityEvent existing = mock(SecurityEvent.class);
        when(events.findByApplicationIdAndIdempotencyKey(42L, "request-123"))
                .thenReturn(Optional.of(existing));

        SecurityEvent result = service.ingest(request(Map.of("client", "web")), 42L, "request-123");

        assertThat(result).isSameAs(existing);
        verify(events, never()).save(any());
        verifyNoInteractions(publisher);
    }

    @Test
    void rejectsAnIdempotencyKeyThatIsTooLong() {
        assertThatThrownBy(() -> service.ingest(request(Map.of()), 42L, "x".repeat(101)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("100 characters");
        verifyNoInteractions(events, publisher);
    }

    @Test
    void rejectsSensitiveMetadataBeforeSaving() {
        SecurityEventRequest request = request(Map.of(
                "client", "web", "nested", Map.of("access_token", "must-not-be-stored")));
        assertThatThrownBy(() -> service.ingest(request, 42L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Sensitive fields");
        verifyNoInteractions(events, publisher);
    }

    @Test
    void rejectsEventsWithFutureTimestamps() {
        SecurityEventRequest request = new SecurityEventRequest(
                "LOGIN_FAILED", "user-1", "192.0.2.5", "/login", "POST",
                401, "session-reference", Instant.now().plusSeconds(600), Map.of());
        assertThatThrownBy(() -> service.ingest(request, 42L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("future");
        verifyNoInteractions(events, publisher);
    }

    private SecurityEventRequest request(Map<String, Object> metadata) {
        return new SecurityEventRequest("login_failed", "user-1", "192.0.2.5",
                "/login", "POST", 401, "session-reference", Instant.now(), metadata);
    }
}
