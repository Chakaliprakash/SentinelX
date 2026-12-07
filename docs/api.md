# API quick reference

Base URL: `http://localhost:8080/api/v1`

## Authentication

- `POST /auth/register` — public registration; creates VIEWER accounts only.
- `POST /auth/login` — public login; returns a short-lived JWT.
- `GET /auth/me` — current account; requires `Authorization: Bearer <token>`.

The first ADMIN is created from `SENTINELX_ADMIN_EMAIL`, `SENTINELX_ADMIN_PASSWORD` and optional `SENTINELX_ADMIN_NAME` environment variables during startup. Existing accounts are never silently promoted.

## User administration

- `GET /users?page=0&size=25` — ADMIN only.
- `PATCH /users/{id}/role` — ADMIN only.

Role request body:

```json
{ "role": "ANALYST" }
```

Supported roles are `ADMIN`, `ANALYST` and `VIEWER`. Public registration always creates VIEWER accounts. Role changes are audited, and SentinelX prevents demoting the last active ADMIN.

## Monitored applications

All application-management endpoints require a JWT.

- `POST /applications` — ADMIN only. Body: `{"name":"Local Demo API"}`.
- `GET /applications` — ADMIN or ANALYST.
- `PATCH /applications/{id}/disable` — ADMIN only.

The create response contains an `ingestionKey`. Save it immediately; the raw key is shown only once. SentinelX stores its SHA-256 hash.

## Event ingestion

`POST /events/ingest` — send the application key in the `X-SentinelX-Key` header. A JWT is not used for this endpoint. Clients may also send an `Idempotency-Key` header (maximum 100 characters); repeated requests with the same key for the same monitored application return the original event instead of creating a duplicate.

Example authentication event:

```json
{
  "eventType": "LOGIN_FAILED",
  "actorId": "user-104",
  "sourceIp": "192.0.2.10",
  "endpoint": "/api/login",
  "httpMethod": "POST",
  "statusCode": 401,
  "sessionId": "opaque-reference-only",
  "occurredAt": "2026-12-07T10:15:30Z",
  "metadata": {
    "authenticationMethod": "password",
    "client": "web"
  }
}
```

For request-volume profiling, send `API_REQUEST` or `HTTP_REQUEST` events with a stable `actorId`. Each event represents one request. The application ID comes from the authenticated key, never from the request body.

Do not send passwords, tokens, cookies, authorization headers, API keys or raw session secrets in metadata. Sensitive metadata keys are rejected. Metadata is limited to 8 KB, and timestamps more than 60 seconds in the future are rejected.

### Read events

- `GET /events?page=0&size=25` — ADMIN, ANALYST or VIEWER.
- `GET /events/actor/{actorId}` — ADMIN or ANALYST.

Page size is limited to 100.

## Alerts

- `GET /alerts?page=0&size=25` — ADMIN, ANALYST or VIEWER.
- `PATCH /alerts/{id}/status` — ADMIN or ANALYST.

Status request:

```json
{ "status": "ACKNOWLEDGED" }
```

Allowed states are `OPEN`, `ACKNOWLEDGED` and `RESOLVED`.

The enabled rules currently detect:
- Five or more `LOGIN_FAILED` events from the same source IP for one monitored application within five minutes.
- A `LOGIN_SUCCESS` event for an actor who had at least three `LOGIN_FAILED` events in the previous ten minutes.

Alerts are deduplicated within a fixed time bucket. These are starter heuristics; tune thresholds against the traffic of the monitored application before using them operationally.

## Detection rule management

- `GET /detection-rules` — ADMIN or ANALYST.
- `POST /detection-rules` — ADMIN only.
- `PUT /detection-rules/{id}` — ADMIN only.

Rule body:

```json
{
  "ruleCode": "API_BURST_BY_ACTOR",
  "name": "High API request volume",
  "eventType": "API_REQUEST",
  "correlationEventType": "",
  "matchField": "ACTOR_ID",
  "thresholdCount": 30,
  "windowSeconds": 60,
  "severity": "HIGH",
  "enabled": true
}
```

Supported match fields are `SOURCE_IP` and `ACTOR_ID`. Thresholds and windows are bounded by request validation. Rule changes are audited and take effect on subsequent ingested events.

## Behavioral anomalies

- `GET /behavior/anomalies?page=0&size=25` — ADMIN, ANALYST or VIEWER.

SentinelX maintains a separate one-minute request-volume baseline for each actor and monitored application. It uses completed minute counts and requires at least 20 samples before scoring. An anomaly is recorded when the current count is at least three standard deviations above the actor's baseline. A zero-variance baseline is skipped rather than producing an unreliable score.

The response includes the observed count, baseline sample count, average, standard deviation, Z-score and a plain-language explanation. This is a starter statistical signal, not proof of an attack; investigate it alongside the event timeline.

## Attack paths

- `GET /attack-paths?applicationId=1&actorId=user-104` — ADMIN, ANALYST or VIEWER.
- Optional: add `&targetEndpoint=GET%20%2Fadmin%2Freports` to request a path to a particular observed endpoint.

SentinelX builds a graph from up to 500 chronological events for the selected actor and monitored application. Nodes represent the actor, source IPs, opaque session references and endpoints. Edges are backed by event IDs and timestamps. Breadth-first search (BFS) returns the shortest observed path to the requested endpoint; when no target is supplied, the latest observed endpoint is selected.

These paths describe recorded telemetry only. They do not prove exploitation, establish authorization, or infer access that was not observed. A missing path means the selected event history did not contain the requested relationship.

## Risk assessment

- `GET /risk/actors/{actorId}?applicationId=1` — ADMIN, ANALYST or VIEWER.

The response includes a 0–100 score, LOW/MEDIUM/HIGH/CRITICAL triage level, each factor's normalized value and weight, and the evidence used. The starter weights are behaviour deviation 30%, latest open/acknowledged actor alert severity 30%, failed logins in the previous 15 minutes 25%, and request volume in the previous five minutes 15%.

Risk thresholds are starter triage settings, not universal security standards. A score is not proof of malicious activity and must not trigger a disruptive response by itself.

## Incidents and audit

- `GET /incidents?page=0&size=25` — ADMIN, ANALYST or VIEWER.
- `PATCH /incidents/{id}/status` — ADMIN or ANALYST.

Status body:

```json
{ "status": "INVESTIGATING" }
```

Allowed incident statuses are `OPEN`, `INVESTIGATING` and `RESOLVED`. Detection matches for the same monitored application and subject are grouped into an active incident. A resolved incident is not reopened by later detections; a new incident is created instead. Status changes are written to the audit log.

## Controlled response requests

Response actions are approval records only. SentinelX does not execute account, session or network changes automatically.

- `POST /incidents/{incidentId}/response-requests` — ADMIN or ANALYST.
- `GET /response-requests?page=0&size=25` — ADMIN or ANALYST.
- `PATCH /response-requests/{id}/review` — ADMIN only.
- `GET /audit-logs?page=0&size=25` — ADMIN only.

Create request body:

```json
{
  "actionType": "REVOKE_SESSION",
  "targetReference": "opaque-session-reference",
  "justification": "The session is linked to a confirmed suspicious login sequence."
}
```

Allowed action types are `REVOKE_SESSION`, `DISABLE_ACCOUNT_TEMPORARILY` and `BLOCK_SOURCE_IP`. Requests start as `PENDING`. An ADMIN may review them with `{"decision":"APPROVED","note":"Reviewed the evidence."}` or `{"decision":"REJECTED","note":"Insufficient evidence."}`. Approval changes the request state only; an external response adapter must be added and separately authorized before any real action can run. Every request and review is audited.

## Operational notes

- JWT access tokens expire after 15 minutes by default.
- Refresh-token rotation and account recovery are not implemented yet.
- Store application keys in the monitored application's secret manager.
- Use a non-production environment and synthetic events while testing.
