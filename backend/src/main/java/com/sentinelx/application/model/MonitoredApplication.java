package com.sentinelx.application.model;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "monitored_applications")
public class MonitoredApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "api_key_hash", nullable = false, unique = true, length = 255)
    private String apiKeyHash;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected MonitoredApplication() {}

    public MonitoredApplication(String name, String apiKeyHash) {
        this.name = name;
        this.apiKeyHash = apiKeyHash;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void disable() {
        this.status = "DISABLED";
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}