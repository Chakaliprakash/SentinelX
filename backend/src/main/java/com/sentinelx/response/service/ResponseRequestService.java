package com.sentinelx.response.service;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.audit.service.AuditLogService;
import com.sentinelx.incident.repository.IncidentRepository;
import com.sentinelx.response.dto.ResponseRequestResponse;
import com.sentinelx.response.model.ResponseRequest;
import com.sentinelx.response.repository.ResponseRequestRepository;

@Service
public class ResponseRequestService {
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
            "REVOKE_SESSION", "DISABLE_ACCOUNT_TEMPORARILY", "BLOCK_SOURCE_IP");

    private final IncidentRepository incidents;
    private final ResponseRequestRepository requests;
    private final AuditLogService audit;

    public ResponseRequestService(IncidentRepository incidents,
                                  ResponseRequestRepository requests,
                                  AuditLogService audit) {
        this.incidents = incidents;
        this.requests = requests;
        this.audit = audit;
    }

    @Transactional
    public ResponseRequestResponse request(long incidentId, String actionType,
                                            String targetReference, String justification,
                                            String requester) {
        if (!incidents.existsById(incidentId)) {
            throw new IllegalArgumentException("Incident not found");
        }
        if (actionType == null || !ALLOWED_ACTIONS.contains(actionType)) {
            throw new IllegalArgumentException("Unsupported response action");
        }
        if (targetReference == null || targetReference.isBlank()
                || targetReference.length() > 160) {
            throw new IllegalArgumentException("Target reference is required and must be at most 160 characters");
        }
        if (justification == null || justification.trim().length() < 20
                || justification.length() > 500) {
            throw new IllegalArgumentException("Justification must be between 20 and 500 characters");
        }

        ResponseRequest saved = requests.save(new ResponseRequest(
                incidentId, actionType, targetReference, justification.trim(), requester));
        audit.record(requester, "RESPONSE_REQUESTED", "RESPONSE_REQUEST", saved.getId(),
                actionType + " requested for incident " + incidentId);
        return ResponseRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<ResponseRequestResponse> latest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }
        return requests.findAllByOrderByCreatedAtDesc(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(ResponseRequestResponse::from);
    }

    @Transactional
    public ResponseRequestResponse review(long id, String decision,
                                          String reviewer, String note) {
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }
        if (note != null && note.length() > 500) {
            throw new IllegalArgumentException("Review note must be at most 500 characters");
        }

        ResponseRequest request = requests.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Response request not found"));
        request.review(decision, reviewer, note);
        audit.record(reviewer, "RESPONSE_" + decision, "RESPONSE_REQUEST", id,
                "Request for incident " + request.getIncidentId());
        return ResponseRequestResponse.from(request);
    }
}
