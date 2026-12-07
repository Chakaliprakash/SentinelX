package com.sentinelx.audit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.audit.model.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}
