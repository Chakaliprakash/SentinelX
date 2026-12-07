package com.sentinelx.application.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.application.model.MonitoredApplication;

public interface MonitoredApplicationRepository extends JpaRepository<MonitoredApplication, Long> {
    Optional<MonitoredApplication> findByApiKeyHashAndStatus(String apiKeyHash, String status);
}