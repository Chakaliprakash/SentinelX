# API quick reference

Base URL: `http://localhost:8080/api/v1`

## Account endpoints

### Register a viewer account

`POST /auth/register`

```json
{
  "fullName": "Demo Viewer",
  "email": "demo@example.com",
  "password": "use-a-long-local-password"
}
```

New registrations receive VIEWER. The public endpoint never accepts a role.

### Login

`POST /auth/login`

The response contains a short-lived access token. Send it as `Authorization: Bearer <token>`.

### Current account

`GET /auth/me` — requires an access token.

## Monitored applications

All application-management endpoints require a logged-in account.

### Register an application

`POST /applications` — ADMIN only.

```json
{ "name": "Local Demo API" }
```

The response includes an `ingestionKey`. Copy it immediately: the raw key is shown only once. SentinelX stores only its SHA-256 hash.

### List applications

`GET /applications` — ADMIN or ANALYST.

### Disable an application key

`PATCH /applications/{id}/disable` — ADMIN only. Disabling an application immediately prevents further ingestion using its key.

## Event ingestion

`POST /events/ingest` — requires the monitored application's key in `X-SentinelX-Key`.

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

The application ID is taken from the authenticated API key, not from the request body. Do not send passwords, tokens, cookies, authorization headers, API keys or raw session secrets in metadata. Sensitive metadata keys are rejected.

### Read events

- `GET /events?page=0&size=25` — ADMIN, ANALYST or VIEWER.
- `GET /events/actor/{actorId}` — ADMIN or ANALYST.

Page size is limited to 100. Event timestamps more than 60 seconds in the future are rejected.

## Operational notes

- Access tokens expire after 15 minutes by default.
- Refresh-token rotation and account recovery are not implemented yet.
- Application keys are high-entropy secrets. Store them in the monitored application's secret manager and never in source control.
- The first ADMIN account still needs a secure provisioning workflow; public registration intentionally creates VIEWER accounts only.
