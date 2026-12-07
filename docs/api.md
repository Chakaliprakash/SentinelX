# API quick reference

Base URL: `http://localhost:8080/api/v1`

## Authentication

- `POST /auth/register` — public registration; creates VIEWER accounts only.
- `POST /auth/login` — public login; returns a short-lived JWT.
- `GET /auth/me` — current account; requires `Authorization: Bearer <token>`.

The first ADMIN is created from `SENTINELX_ADMIN_EMAIL`, `SENTINELX_ADMIN_PASSWORD` and optional `SENTINELX_ADMIN_NAME` environment variables during startup. Existing accounts are never silently promoted.

## Monitored applications

All application-management endpoints require a JWT.

### Register an application

`POST /applications` — ADMIN only.

```json
{ "name": "Local Demo API" }
```

The response contains an `ingestionKey`. Save it immediately; the raw key is shown only once. SentinelX stores its SHA-256 hash.

### List applications

`GET /applications` — ADMIN or ANALYST.

### Disable an application

`PATCH /applications/{id}/disable` — ADMIN only.

## Event ingestion

`POST /events/ingest` — send the application key in the `X-SentinelX-Key` header. A JWT is not used for this endpoint.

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

The application ID comes from the authenticated key, never from the request body. Do not send passwords, tokens, cookies, authorization headers, API keys or raw session secrets in metadata. Sensitive metadata keys are rejected.

### Read events

- `GET /events?page=0&size=25` — ADMIN, ANALYST or VIEWER.
- `GET /events/actor/{actorId}` — ADMIN or ANALYST.

Page size is limited to 100. Events more than 60 seconds in the future are rejected.

## Alerts

- `GET /alerts?page=0&size=25` — ADMIN, ANALYST or VIEWER.
- `PATCH /alerts/{id}/status` — ADMIN or ANALYST.

Status request:

```json
{ "status": "ACKNOWLEDGED" }
```

Allowed states are `OPEN`, `ACKNOWLEDGED` and `RESOLVED`.

The enabled rules currently detect two patterns:\n\n- Five or more `LOGIN_FAILED` events from the same source IP for one monitored application within five minutes.\n- A `LOGIN_SUCCESS` event for an actor who had at least three `LOGIN_FAILED` events in the previous ten minutes.\n\nAlerts are deduplicated within a fixed time bucket. These are starter heuristics; tune thresholds against the traffic of the monitored application before using them operationally.

## Operational notes

- JWT access tokens expire after 15 minutes by default.
- Refresh-token rotation and account recovery are not implemented yet.
- Store application keys in the monitored application's secret manager.
- Use a non-production environment and synthetic events while testing.
