package com.sentinelx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class MySqlSchemaIntegrationTest {
    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("sentinelx")
            .withUsername("sentinelx_test")
            .withPassword("sentinelx_test");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("security.jwt.secret", () ->
                "c2VudGluZWx4LXRlc3Qta2V5LXNlY3JldC1mb3ItaW50ZWdyYXRpb24=");
    }

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void flywayCreatesTheCurrentSentinelXSchema() {
        assertTableExists("security_events");
        assertTableExists("detection_matches");
        assertTableExists("behavior_profiles");
        assertTableExists("behavior_anomalies");
        assertTableExists("incidents");
        assertTableExists("incident_detection_matches");
        assertTableExists("audit_logs");
        assertTableExists("response_requests");
    }

    private void assertTableExists(String tableName) {
        Integer count = jdbc.queryForObject(
                "select count(*) from information_schema.tables " +
                        "where table_schema = database() and table_name = ?",
                Integer.class, tableName);
        assertEquals(1, count, "Expected Flyway to create table " + tableName);
    }
}
