package com.sentinelx.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class ApiKeyHasherTest {
    @Test
    void sameKeyAlwaysProducesSameHash() {
        String key = "sx_live_a-random-high-entropy-key";
        assertThat(ApiKeyHasher.hash(key)).isEqualTo(ApiKeyHasher.hash(key));
    }

    @Test
    void differentKeysProduceDifferentHashes() {
        assertThat(ApiKeyHasher.hash("sx_live_first"))
                .isNotEqualTo(ApiKeyHasher.hash("sx_live_second"));
    }

    @Test
    void storedValueDoesNotContainTheRawKey() {
        String key = "sx_live_do-not-store-this";
        assertThat(ApiKeyHasher.hash(key)).doesNotContain(key);
    }
}