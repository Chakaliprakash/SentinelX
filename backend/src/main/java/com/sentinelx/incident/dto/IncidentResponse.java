package com.sentinelx.incident.dto;

import java.time.Instant;
import java.util.List;

import com.sentinelx.incident.model.Incident;

public record IncidentResponse(
        Long id,
        Long applicationId,
        String subjectKey,
        String title,
        String severity,
        String status,
        Instant firstSeen,
        Instant lastSeen,
        int detectionCount,
        List<Long> detectionMatchIds
) {
    public static IncidentResponse from(Incident incident) {
        List<Long> matchIds = incident.getDetections().stream()
                .map(match -> match.getId())
                .filter(id -> id != null)
                .toList();
        return new IncidentResponse(incident.getId(), incident.getApplicationId(),
                incident.getSubjectKey(), incident.getTitle(), incident.getSeverity(),
                incident.getStatus(), incident.getFirstSeen(), incident.getLastSeen(),
                matchIds.size(), matchIds);
    }
}
