package com.sentinelx.incident.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.detection.model.DetectionMatch;
import com.sentinelx.incident.model.Incident;
import com.sentinelx.incident.repository.IncidentRepository;

@Service
public class IncidentCorrelationService {
    private static final List<String> ACTIVE_STATUSES = List.of("OPEN", "INVESTIGATING");

    private final IncidentRepository incidents;

    public IncidentCorrelationService(IncidentRepository incidents) {
        this.incidents = incidents;
    }

    @Transactional
    public void attach(DetectionMatch match) {
        Incident incident = incidents
                .findFirstByApplicationIdAndSubjectKeyAndStatusInOrderByLastSeenDesc(
                        match.getApplicationId(), match.getSubjectKey(), ACTIVE_STATUSES)
                .orElseGet(() -> new Incident(match));

        if (incident.getId() != null) {
            incident.addDetection(match);
        }
        incidents.save(incident);
    }
}
