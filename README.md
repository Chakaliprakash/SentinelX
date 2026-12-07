# SentinelX

**Intelligent Cyber Attack Detection & Response Platform**

SentinelX is a Java-first security monitoring platform for applications you own or are authorized to test. It collects security events, evaluates deterministic detection rules, builds actor behaviour baselines, constructs evidence-backed attack paths and raises explainable alerts.

The backend is a modular monolith. Detection decisions come from Java rules and event history. AI-assisted incident explanations are optional and will never be the authority for detection or response.

## Current status

**Backend detection and investigation are under active development.**

- [x] Java 21 / Spring Boot 3 Maven project
- [x] MySQL schema managed with Flyway
- [x] JWT authentication and role-based access
- [x] Secure first-admin provisioning through environment settings
- [x] Monitored application registration and one-time API keys
- [x] API-key protected event ingestion and metadata validation
- [x] Persistent failed-login burst and login-sequence detection
- [x] Alert listing and status updates
- [x] Per-actor request-volume baselines and statistical anomaly scoring
- [x] Read-only behaviour anomaly API
- [x] Event-backed attack graph and BFS path analysis\n- [x] Explainable weighted actor risk scoring API
- [ ] Event idempotency and retention policy
- [ ] Incident lifecycle and evidence correlation
- [ ] Controlled response and audit history
- [ ] React dashboard and event simulator

## Dashboard\n\nThe React dashboard lives in `frontend/`. Start the API first, then run:\n\n```bash\ncd frontend\nnpm install\nnpm run dev\n```\n\nOpen `http://localhost:5173`. Set `VITE_API_BASE_URL` in `frontend/.env` when the API is hosted somewhere other than `http://localhost:8080/api/v1`. Configure the backend `CORS_ALLOWED_ORIGIN` to the dashboard origin before deployment.\n\n## Technology

Java 21 · Spring Boot 3 · Spring Security · Spring Data JPA · MySQL 8 · Flyway · JJWT · JUnit 5 · Mockito

Redis, React and Docker are planned for later milestones.

## Local development

Requirements: JDK 21, Maven 3.9+ and MySQL 8.

1. Create a MySQL database named `sentinelx`.
2. Copy the root `.env.example` to a root `.env` file and set your local database password, JWT secret and first admin credentials. The root `.env` is loaded whether Maven is started from the repository root or the `backend` directory.
3. Run:

```bash
cd backend
mvn spring-boot:run
```

Flyway applies the database migrations on startup. The health endpoint is `/actuator/health`; the API base path is `/api/v1`.

See [API quick reference](docs/api.md), [architecture](docs/architecture.md), [threat model](docs/threat-model.md) and [roadmap](docs/roadmap.md).

## Engineering principles

1. Monitor only systems with explicit authorization.
2. Never store passwords, tokens, cookies, API keys or authorization headers in event metadata.
3. Treat incoming telemetry as untrusted input.
4. Keep detections explainable, reproducible and covered by tests.
5. Require authorization and audit trails for disruptive response actions.
6. Prefer safe recommendations before automated response.
