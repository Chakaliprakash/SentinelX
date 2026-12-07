package com.sentinelx.response.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.response.dto.ResponseRequestResponse;
import com.sentinelx.response.service.ResponseRequestService;

@RestController
@RequestMapping("/api/v1")
public class ResponseRequestController {
    private final ResponseRequestService requests;

    public ResponseRequestController(ResponseRequestService requests) {
        this.requests = requests;
    }

    @GetMapping("/response-requests")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public Page<ResponseRequestResponse> latest(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return requests.latest(page, size);
    }

    @PostMapping("/incidents/{incidentId}/response-requests")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseRequestResponse request(@PathVariable long incidentId,
                                           @RequestBody CreateResponseBody body,
                                           Authentication authentication) {
        return requests.request(incidentId, body.actionType(), body.targetReference(),
                body.justification(), authentication.getName());
    }

    @PatchMapping("/response-requests/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseRequestResponse review(@PathVariable long id,
                                          @RequestBody ReviewBody body,
                                          Authentication authentication) {
        return requests.review(id, body.decision(), authentication.getName(), body.note());
    }

    public record CreateResponseBody(String actionType, String targetReference, String justification) {}
    public record ReviewBody(String decision, String note) {}
}
