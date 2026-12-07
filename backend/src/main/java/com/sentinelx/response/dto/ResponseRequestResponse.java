package com.sentinelx.response.dto;

import java.time.Instant;
import com.sentinelx.response.model.ResponseRequest;

public record ResponseRequestResponse(
        Long id,
        Long incidentId,
        String actionType,
        String targetReference,
        String justification,
        String status,
        String requestedBy,
        String reviewedBy,
        String reviewNote,
        Instant createdAt,
        Instant reviewedAt
) {
    public static ResponseRequestResponse from(ResponseRequest request) {
        return new ResponseRequestResponse(request.getId(), request.getIncidentId(),
                request.getActionType(), request.getTargetReference(),
                request.getJustification(), request.getStatus(), request.getRequestedBy(),
                request.getReviewedBy(), request.getReviewNote(),
                request.getCreatedAt(), request.getReviewedAt());
    }
}
