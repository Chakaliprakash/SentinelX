package com.sentinelx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/sentinelx?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
        "spring.datasource.username=root",
        "spring.datasource.password=sentinelx_ci",
        "security.jwt.secret=c2VudGluZWx4LXRlc3Qta2V5LXNlY3JldC1mb3ItaW50ZWdyYXRpb24="
})
@EnabledIfSystemProperty(named = "sentinelx.mysql.integration", matches = "true")
class MySqlSchemaIntegrationTest {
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
        assertColumnExists("security_events", "idempotency_key");
    }

    private void assertColumnExists(String tableName, String columnName) {
        Integer count = jdbc.queryForObject(
                "select count(*) from information_schema.columns " +
                        "where table_schema = database() and table_name = ? and column_name = ?",
                Integer.class, tableName, columnName);
        assertEquals(1, count, "Expected Flyway to add " + tableName + "." + columnName);
    }

    private void assertTableExists(String tableName) {
        Integer count = jdbc.queryForObject(
                "select count(*) from information_schema.tables " +
                        "where table_schema = database() and table_name = ?",
                Integer.class, tableName);
        assertEquals(1, count, "Expected Flyway to create table " + tableName);
    }
}
