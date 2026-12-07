# API quick reference

Base URL: `http://localhost:8080/api/v1`

## Public endpoints

### Register a viewer account

`POST /auth/register`

```json
{
  "fullName": "Demo Analyst",
  "email": "demo@example.com",
  "password": "use-a-long-local-password"
}
```

New registrations receive the VIEWER role. Elevated roles must be granted by an administrator; the public registration endpoint never accepts a role from the client.

### Login

`POST /auth/login`

```json
{
  "email": "demo@example.com",
  "password": "use-the-password-you-registered"
}
```

The response contains a short-lived access token. Send it as `Authorization: Bearer <token>`.

## Authenticated endpoints

- `GET /auth/me` — current account and assigned roles.
- `GET /system/status` — public service status (no account required).

Access tokens expire after 15 minutes by default. Refresh-token rotation and account recovery are not implemented yet.
