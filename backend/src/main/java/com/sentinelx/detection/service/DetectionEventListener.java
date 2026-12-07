package com.sentinelx.detection.service;

import com.sentinelx.behavior.service.BehaviorProfileService;
import com.sentinelx.ingestion.event.SecurityEventRecordedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DetectionEventListener {
    private final DetectionEngine engine;
    private final BehaviorProfileService behaviorProfiles;

    public DetectionEventListener(DetectionEngine engine, BehaviorProfileService behaviorProfiles) {
        this.engine = engine;
        this.behaviorProfiles = behaviorProfiles;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEventRecorded(SecurityEventRecordedEvent event) {
        engine.evaluate(event.event());
        behaviorProfiles.observe(event.event());
    }
}
