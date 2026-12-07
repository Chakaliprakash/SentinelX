package com.sentinelx.audit.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.audit.model.AuditLog;
import com.sentinelx.audit.repository.AuditLogRepository;

@Service
public class AuditLogService {
    private final AuditLogRepository logs;

    public AuditLogService(AuditLogRepository logs) {
        this.logs = logs;
    }

    @Transactional
    public void record(String actorEmail, String action, String entityType,
                       Long entityId, String details) {
        String actor = actorEmail == null || actorEmail.isBlank() ? "system" : actorEmail;
        logs.save(new AuditLog(actor, action, entityType, entityId, details));
    }
}
