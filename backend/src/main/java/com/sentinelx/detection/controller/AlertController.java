package com.sentinelx.detection.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.sentinelx.detection.dto.AlertResponse;
import com.sentinelx.detection.service.AlertService;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {
    private final AlertService alerts;

    public AlertController(AlertService alerts) {
        this.alerts = alerts;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    public Page<AlertResponse> latest(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "25") int size) {
        return alerts.latest(page, size);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public AlertResponse updateStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        return alerts.updateStatus(id, request.status());
    }

    public record StatusRequest(String status) {}
}