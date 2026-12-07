package com.sentinelx.ingestion.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.application.model.MonitoredApplication;
import com.sentinelx.ingestion.dto.SecurityEventRequest;
import com.sentinelx.ingestion.model.SecurityEvent;
import com.sentinelx.ingestion.service.SecurityEventService;

@RestController
@RequestMapping("/api/v1/events")
public class SecurityEventController {
    private final SecurityEventService service;

    public SecurityEventController(SecurityEventService service) {
        this.service = service;
    }

    @PostMapping("/ingest")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('INGESTOR')")
    public SecurityEvent ingest(@AuthenticationPrincipal MonitoredApplication application,
                                @Valid @RequestBody SecurityEventRequest request,
                                @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return service.ingest(request, application.getId(), idempotencyKey);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    public Page<SecurityEvent> latest(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return service.latest(page, size);
    }

    @GetMapping("/actor/{actorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public Page<SecurityEvent> byActor(
            @PathVariable String actorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return service.byActor(actorId, page, size);
    }
}
