# SentinelX Architecture

## Architectural style

SentinelX starts as a modular monolith. Modules communicate through application services and domain events. This keeps deployment simple while preserving clear boundaries.

## Event lifecycle

1. A monitored application submits a normalized event using an application-specific ingestion credential.
2. The API validates payload size, required fields, timestamp range and event type.
3. The event is persisted before asynchronous analysis begins.
4. Detection rules evaluate the event and relevant recent activity.
5. Correlation groups related detections into an incident.
6. Risk scoring records the score and contributing factors.
7. Analysts review evidence and approve or reject proposed response actions.
8. Administrative decisions and response results are audited.

## Module boundaries

- auth: dashboard identity, authentication and roles.
- application: monitored application registration and credential lifecycle.
- ingestion: event DTOs, validation, normalization and persistence.
- detection: deterministic rules and detection matches.
- behavior: user activity baselines and statistical deviations.
- attackgraph: typed nodes, relationships and graph algorithms.
- risk: explainable risk calculation.
- incident: incident lifecycle and evidence.
- response: approval workflow and controlled action executors.
- audit: append-only administrative history.
- analytics: dashboard aggregates.
- ai: optional evidence-grounded incident explanations.

## Reliability and safety

Persist events before asynchronous processing. Make ingestion idempotent. Bound event payload sizes and retention. Use UTC timestamps. Never log credentials or raw authorization headers. Apply role checks at service boundaries. Response actions must be authorized, auditable and safe to retry. AI output is advisory and cannot directly execute actions.
