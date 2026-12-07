package com.sentinelx.application.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.application.dto.*;
import com.sentinelx.application.model.MonitoredApplication;
import com.sentinelx.application.repository.MonitoredApplicationRepository;

@Service
public class MonitoredApplicationService {
    private final MonitoredApplicationRepository applications;
    private final SecureRandom random = new SecureRandom();

    public MonitoredApplicationService(MonitoredApplicationRepository applications) {
        this.applications = applications;
    }

    @Transactional
    public ApplicationCreatedResponse register(CreateApplicationRequest request) {
        byte[] secret = new byte[32];
        random.nextBytes(secret);
        String rawKey = "sx_live_" + Base64.getUrlEncoder().withoutPadding().encodeToString(secret);

        MonitoredApplication app = applications.save(new MonitoredApplication(
                request.name().trim(), ApiKeyHasher.hash(rawKey)));

        return new ApplicationCreatedResponse(
                app.getId(), app.getName(), app.getStatus(), Instant.now(), rawKey);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> list() {
        return applications.findAll().stream()
                .map(app -> new ApplicationResponse(
                        app.getId(), app.getName(), app.getStatus(), app.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void disable(long id) {
        MonitoredApplication app = applications.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        app.disable();
    }

    @Transactional(readOnly = true)
    public Optional<MonitoredApplication> findActiveByKey(String rawKey) {
        if (rawKey == null || !rawKey.startsWith("sx_live_")) {
            return Optional.empty();
        }
        return applications.findByApiKeyHashAndStatus(ApiKeyHasher.hash(rawKey), "ACTIVE");
    }
}