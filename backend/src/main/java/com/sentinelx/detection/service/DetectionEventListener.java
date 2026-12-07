package com.sentinelx.detection.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.sentinelx.ingestion.event.SecurityEventRecordedEvent;

@Component
public class DetectionEventListener {
    private final DetectionEngine engine;

    public DetectionEventListener(DetectionEngine engine) {
        this.engine = engine;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEventRecorded(SecurityEventRecordedEvent event) {
        engine.evaluate(event.event());
    }
}