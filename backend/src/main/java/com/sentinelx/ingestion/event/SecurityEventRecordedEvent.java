package com.sentinelx.ingestion.event;

import com.sentinelx.ingestion.model.SecurityEvent;

public record SecurityEventRecordedEvent(SecurityEvent event) {}