# SentinelX

**Intelligent Cyber Attack Detection & Response Platform**

SentinelX is a Java-first security monitoring platform for applications you own or are authorized to test. It collects security events, evaluates deterministic detection rules, learns actor behaviour baselines, traces observed attack paths, scores risk and groups detections into incidents.

The backend is a modular monolith. Detection decisions come from Java rules and event history. AI-assisted incident explanations are optional and will never be the authority for detection or response.

## Current status

**Backend investigation and dashboard are under active development.**

- [x] Java 21 / Spring Boot 3 Maven project
- [x] MySQL schema managed with Flyway
- [x] JWT authentication and role-based access
- [x] Secure first-admin provisioning through environment settings
- [x] Monitored application registration and one-time API keys
- [x] API-key protected event ingestion and metadata validation
- [x] Optional event idempotency keys scoped to each monitored application
- [x] Persistent failed-login burst and login-sequence detection
- [x] Alert listing and status updates
- [x] Per-actor request-volume baselines and statistical anomaly scoring
- [x] Event-backed attack graph and BFS path analysis
- [x] Explainable weighted actor risk scoring API
- [x] Incident grouping and analyst status workflow
- [x] Audit records for incident and response-request changes\n- [x] Admin-reviewed response request workflow (approval only; no automatic execution)
- [x] React dashboard with login, overview, alerts, events, behaviour, attack paths and risk views
- [ ] Event idempotency and retention policy
- [ ] Safe response adapters and execution audit
- [ ] Simulator scenarios and false-positive checks
- [ ] Optional Gemini incident explanations
- [ ] MySQL integration tests and deployment setup

## Technology

Java 21 · Spring Boot 3 · Spring Security · Spring Data JPA · MySQL 8 · Flyway · JJWT · JUnit 5 · Mockito · React · Vite

Redis and Docker are planned for later milestones.

## Local development

Requirements: JDK 21, Maven 3.9+, Node.js 22+ and MySQL 8.

1. Create a MySQL database named `sentinelx`.
2. Copy the root `.env.example` to a root `.env` file. Set your database password, a private Base64 JWT secret and the first admin credentials. Never commit `.env`.
3. Start the backend:

```bash
cd backend
mvn spring-boot:run
```

Flyway applies database migrations on startup. The health endpoint is `/actuator/health`; the API base path is `/api/v1`.

4. In a second terminal, start the dashboard:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The dashboard uses `http://localhost:8080/api/v1` by default. Override `VITE_API_BASE_URL` in `frontend/.env` if needed. Set backend `CORS_ALLOWED_ORIGIN` to the deployed dashboard origin before hosting the frontend elsewhere.

See [API quick reference](docs/api.md), [architecture](docs/architecture.md), [threat model](docs/threat-model.md) and [roadmap](docs/roadmap.md).

## Synthetic event simulator

The JDK-only simulator sends synthetic request telemetry to a monitored application. It builds a 21-minute baseline, then optionally generates a request burst to exercise behaviour scoring.

Set the one-time ingestion key in your terminal (do not paste it into source code):

```powershell
$env:SENTINELX_INGESTION_KEY = "sx_live_your_key"
java tools/EventSimulator.java http://localhost:8080 demo-user burst
```

Use `normal` instead of `burst` to send steady traffic. The simulator sends only synthetic `API_REQUEST` events to the base URL you provide. Use it only against an application you own or are authorized to monitor.

## Engineering principles

1. Monitor only systems with explicit authorization.
2. Never store passwords, tokens, cookies, API keys or authorization headers in event metadata.
3. Treat incoming telemetry as untrusted input.
4. Keep detections explainable, reproducible and covered by tests.
5. Require authorization and audit trails for disruptive response actions.
6. Prefer safe recommendations before automated response.
