# SentinelX

**Intelligent Cyber Attack Detection & Response Platform**

SentinelX is a Java-first security monitoring platform for applications you own or are authorized to test. It collects security events, evaluates deterministic detection rules, builds actor behaviour baselines, constructs evidence-backed attack paths and raises explainable alerts.

The backend is a modular monolith. Detection decisions come from Java rules and event history. AI-assisted incident explanations are optional and will never be the authority for detection or response.

## Current status

**Backend and dashboard are under active development.**

- [x] Java 21 / Spring Boot 3 Maven project
- [x] MySQL schema managed with Flyway
- [x] JWT authentication and role-based access\n- [x] Admin user management and audited role changes
- [x] Secure first-admin provisioning through environment settings
- [x] Monitored application registration and one-time API keys
- [x] API-key protected, idempotent event ingestion
- [x] Persistent failed-login burst and login-sequence detection
- [x] Configurable detection rules
- [x] Alert listing and status updates
- [x] Per-actor request-volume baselines and statistical anomaly scoring
- [x] Event-backed attack graph and BFS path API
- [x] Explainable weighted actor risk scoring
- [x] Incident correlation and investigation status
- [x] Analyst response requests with admin review and audit history
- [x] React dashboard for investigation workflows
- [x] Synthetic event simulator for normal, burst and login scenarios
- [x] MySQL schema integration test in CI
- [ ] Safe response adapters (approval does not execute external actions)
- [ ] Event retention policy
- [ ] Broader API integration tests and deployment guide
- [ ] Optional Gemini incident explanations

## Technology

Java 21 · Spring Boot 3 · Spring Security · Spring Data JPA · MySQL 8 · Flyway · JJWT · JUnit 5 · Mockito · React · Vite

## Local development

Requirements: JDK 21, Maven 3.9+, Node.js 22 and MySQL 8.

1. Create a MySQL database named `sentinelx`.
2. Copy the root `.env.example` to a root `.env` file and set your local database password, JWT secret and first admin credentials. The root `.env` is loaded whether Maven is started from the repository root or the `backend` directory.
3. Start the backend:

```powershell
cd backend
mvn spring-boot:run
```

4. In another terminal, start the dashboard:

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

The dashboard defaults to `http://localhost:5173`; the backend API is `http://localhost:8080/api/v1`. Flyway applies database migrations on backend startup.

See [API quick reference](docs/api.md), [simulator guide](docs/simulator.md), [architecture](docs/architecture.md), [threat model](docs/threat-model.md) and [roadmap](docs/roadmap.md).

## Engineering principles

1. Monitor only systems with explicit authorization.
2. Never store passwords, tokens, cookies, API keys or authorization headers in event metadata.
3. Treat incoming telemetry as untrusted input.
4. Keep detections explainable, reproducible and covered by tests.
5. Require authorization and audit trails for disruptive response actions.
6. Prefer safe recommendations before automated response.
