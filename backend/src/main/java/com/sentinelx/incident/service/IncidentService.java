package com.sentinelx.incident.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.audit.service.AuditLogService;
import com.sentinelx.incident.dto.IncidentResponse;
import com.sentinelx.incident.model.Incident;
import com.sentinelx.incident.repository.IncidentRepository;

@Service
public class IncidentService {
    private final IncidentRepository incidents;
    private final AuditLogService audit;

    public IncidentService(IncidentRepository incidents, AuditLogService audit) {
        this.incidents = incidents;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Page<IncidentResponse> latest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }
        return incidents.findAllByOrderByLastSeenDesc(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "lastSeen")))
                .map(IncidentResponse::from);
    }

    @Transactional
    public IncidentResponse updateStatus(long id, String status, String actorEmail) {
        if (!"OPEN".equals(status) && !"INVESTIGATING".equals(status)
                && !"RESOLVED".equals(status)) {
            throw new IllegalArgumentException("Status must be OPEN, INVESTIGATING or RESOLVED");
        }

        Incident incident = incidents.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found"));
        String previous = incident.getStatus();
        incident.updateStatus(status);
        audit.record(actorEmail, "INCIDENT_STATUS_CHANGED", "INCIDENT", id,
                previous + " -> " + status);
        return IncidentResponse.from(incident);
    }
}
