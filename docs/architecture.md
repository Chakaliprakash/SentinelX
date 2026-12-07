# SentinelX Architecture

## Architectural style

SentinelX is a modular monolith. Modules communicate through application services and domain events. This keeps deployment simple while preserving clear boundaries.

## Event lifecycle

1. A monitored application submits a normalized event using an application-specific ingestion credential.
2. The API validates payload size, required fields, timestamp range and event type.
3. The event is persisted before analysis begins.
4. Deterministic detection rules evaluate the event and relevant recent activity.
5. Behaviour profiles update per-actor request baselines and score unusual volumes.
6. The attack graph projects observed actors, source addresses, opaque sessions and endpoints into a graph. BFS finds shortest event-backed paths.
7. Incident correlation groups related detections and calculates explainable risk.
8. Analysts review evidence and approve or reject proposed response actions.
9. Administrative decisions and response results are audited.

## Module boundaries

- auth: dashboard identity, authentication and roles.
- application: monitored application registration and credential lifecycle.
- ingestion: event DTOs, validation, normalization and persistence.
- detection: deterministic rules and detection matches.
- behavior: user activity baselines and statistical deviations.
- attackgraph: event-backed nodes, relationships and BFS path analysis.
- risk: weighted actor risk assessment with factor-level evidence.
- incident: incident lifecycle and evidence.
- response: approval workflow and controlled action executors.
- audit: append-only administrative history.
- analytics: dashboard aggregates.
- ai: optional evidence-grounded incident explanations.

## Graph interpretation

The current graph is built from recorded events, not from theoretical permissions. An actor-to-session edge and session-to-endpoint edge exist only when the same telemetry record contains those values. Each edge retains the source event ID and occurrence time. Graph queries are scoped to one monitored application and actor and are limited to the latest 500 chronological events.

A path is evidence of recorded relationships, not proof of exploitation or authorization. The graph must not invent lateral movement or privilege transitions from endpoint names alone.

## Reliability and safety

Persist events before analysis. Make ingestion idempotent. Bound event payload sizes and retention. Use UTC timestamps. Never log credentials or raw authorization headers. Apply role checks at service boundaries. Response actions must be authorized, auditable and safe to retry. AI output is advisory and cannot directly execute actions.
