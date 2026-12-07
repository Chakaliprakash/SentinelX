package com.sentinelx.detection.service;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sentinelx.detection.dto.AlertResponse;
import com.sentinelx.detection.model.DetectionMatch;
import com.sentinelx.detection.repository.DetectionMatchRepository;

@Service
public class AlertService {
    private final DetectionMatchRepository matches;

    public AlertService(DetectionMatchRepository matches) {
        this.matches = matches;
    }

    @Transactional(readOnly = true)
    public Page<AlertResponse> latest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }
        return matches.findAllByOrderByDetectedAtDesc(PageRequest.of(page, size))
                .map(this::toResponse);
    }

    @Transactional
    public AlertResponse updateStatus(long id, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!java.util.Set.of("OPEN", "ACKNOWLEDGED", "RESOLVED").contains(normalized)) {
            throw new IllegalArgumentException("Status must be OPEN, ACKNOWLEDGED or RESOLVED");
        }
        DetectionMatch match = matches.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found"));
        match.updateStatus(normalized);
        return toResponse(match);
    }

    private AlertResponse toResponse(DetectionMatch match) {
        return new AlertResponse(match.getId(), match.getRule().getRuleCode(),
                match.getRule().getName(), match.getApplicationId(), match.getTriggerEventId(),
                match.getSubjectKey(), match.getObservedCount(), match.getWindowStartedAt(),
                match.getDetectedAt(), match.getSeverity(), match.getStatus(), match.getSummary());
    }
}