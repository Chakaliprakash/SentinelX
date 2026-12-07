package com.sentinelx.incident.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.incident.dto.IncidentResponse;
import com.sentinelx.incident.service.IncidentService;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {
    private final IncidentService incidents;

    public IncidentController(IncidentService incidents) {
        this.incidents = incidents;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    public Page<IncidentResponse> latest(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return incidents.latest(page, size);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public IncidentResponse updateStatus(@PathVariable long id,
                                         @RequestBody StatusRequest request,
                                         Authentication authentication) {
        return incidents.updateStatus(id, request.status(), authentication.getName());
    }

    public record StatusRequest(String status) {}
}
