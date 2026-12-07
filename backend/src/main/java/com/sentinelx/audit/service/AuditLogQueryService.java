package com.sentinelx.audit.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.audit.dto.AuditLogResponse;
import com.sentinelx.audit.repository.AuditLogRepository;

@Service
public class AuditLogQueryService {
    private final AuditLogRepository logs;

    public AuditLogQueryService(AuditLogRepository logs) {
        this.logs = logs;
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> latest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }
        return logs.findAllByOrderByCreatedAtDesc(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(AuditLogResponse::from);
    }
}
