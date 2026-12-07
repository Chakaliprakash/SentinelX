package com.sentinelx.audit.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.audit.dto.AuditLogResponse;
import com.sentinelx.audit.service.AuditLogQueryService;

@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditLogController {
    private final AuditLogQueryService logs;

    public AuditLogController(AuditLogQueryService logs) {
        this.logs = logs;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<AuditLogResponse> latest(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return logs.latest(page, size);
    }
}
