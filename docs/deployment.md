# Local Docker deployment

SentinelX can run as three containers: MySQL 8.4, the Java 21 Spring Boot API and the React dashboard served by Nginx.

## 1. Configure secrets

Copy the root example file and edit it locally:

```powershell
Copy-Item .env.example .env
```

Set a strong unique database password, a private JWT secret, and the initial administrator email/password. Do not commit `.env`.

Generate a JWT secret with OpenSSL:

```powershell
openssl rand -base64 32
```

The Compose configuration requires `DB_PASSWORD`, `JWT_SECRET`, `SENTINELX_ADMIN_EMAIL` and `SENTINELX_ADMIN_PASSWORD`.

## 2. Start the stack

From the repository root:

```powershell
docker compose up --build -d
docker compose ps
docker compose logs -f backend
```

Open:

- Dashboard: http://localhost:5173
- API health: http://localhost:8080/actuator/health

Sign in with the first-admin credentials from your local `.env`. Flyway creates and validates the schema at backend startup.

## 3. Stop and reset

Stop containers while retaining database data:

```powershell
docker compose down
```

To delete the local database volume as well (irreversible):

```powershell
docker compose down -v
```

## Operational notes

- The MySQL volume persists between container restarts.
- Back up the MySQL volume/database before upgrades or resets.
- Use a reverse proxy with HTTPS and restrict database access before exposing this stack outside localhost.
- Set `CORS_ALLOWED_ORIGIN` to the exact dashboard origin when deploying.
- The initial administrator is provisioned once; changing environment credentials does not silently promote an existing user.
- Response approval is an audited workflow only. It does not execute external account, session or network changes.
- Configure production secrets in the hosting platform's secret manager, not in Git or container images.
