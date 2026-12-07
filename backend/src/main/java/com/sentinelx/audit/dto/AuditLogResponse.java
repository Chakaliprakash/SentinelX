package com.sentinelx.audit.dto;

import java.time.Instant;
import com.sentinelx.audit.model.AuditLog;

public record AuditLogResponse(Long id, String actorEmail, String action,
                               String entityType, Long entityId,
                               String details, Instant createdAt) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getActorEmail(), log.getAction(),
                log.getEntityType(), log.getEntityId(), log.getDetails(), log.getCreatedAt());
    }
}
