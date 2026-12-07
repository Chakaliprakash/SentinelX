package com.sentinelx.application.controller;

import java.util.List;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.application.dto.*;
import com.sentinelx.application.service.MonitoredApplicationService;

@RestController
@RequestMapping("/api/v1/applications")
public class MonitoredApplicationController {
    private final MonitoredApplicationService service;

    public MonitoredApplicationController(MonitoredApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApplicationCreatedResponse register(@Valid @RequestBody CreateApplicationRequest request) {
        return service.register(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public List<ApplicationResponse> list() {
        return service.list();
    }

    @PatchMapping("/{id}/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void disable(@PathVariable long id) {
        service.disable(id);
    }
}