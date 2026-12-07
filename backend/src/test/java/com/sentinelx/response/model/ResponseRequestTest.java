package com.sentinelx.response.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ResponseRequestTest {
    @Test
    void requiresApprovalBeforeARequestCanBeMarkedApproved() {
        ResponseRequest request = new ResponseRequest(
                4L, "REVOKE_SESSION", "session-ref-42",
                "The session is linked to a confirmed suspicious login sequence.",
                "analyst@example.com");
        assertEquals("PENDING", request.getStatus());
        request.review("APPROVED", "admin@example.com", "Reviewed the event timeline.");
        assertEquals("APPROVED", request.getStatus());
        assertEquals("admin@example.com", request.getReviewedBy());
    }

    @Test
    void preventsRequesterFromReviewingTheirOwnRequest() {
        ResponseRequest request = new ResponseRequest(4L, "REVOKE_SESSION", "session-ref-42",
                "The session is linked to a confirmed suspicious login sequence.",
                "analyst@example.com");
        assertThrows(IllegalArgumentException.class,
                () -> request.review("APPROVED", "analyst@example.com", "Self approval"));
        assertEquals("PENDING", request.getStatus());
    }

    @Test
    void preventsARequestFromBeingReviewedTwice() {
        ResponseRequest request = new ResponseRequest(
                4L, "BLOCK_SOURCE_IP", "192.0.2.8",
                "Repeated hostile requests were observed from this source address.",
                "analyst@example.com");
        request.review("REJECTED", "admin@example.com", "Insufficient evidence.");
        assertThrows(IllegalArgumentException.class,
                () -> request.review("APPROVED", "other-admin@example.com", "Changed decision"));
    }
}
