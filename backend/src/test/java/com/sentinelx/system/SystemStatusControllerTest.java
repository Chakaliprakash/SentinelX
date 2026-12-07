package com.sentinelx.system;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

class SystemStatusControllerTest {

    private final SystemStatusController controller = new SystemStatusController();

    @Test
    void returnsServiceStatus() {
        Map<String, Object> response = controller.status();

        assertThat(response)
                .containsEntry("service", "SentinelX")
                .containsEntry("status", "UP")
                .containsKey("timestamp");
    }
}