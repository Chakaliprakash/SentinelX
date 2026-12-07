# SentinelX

**Intelligent Cyber Attack Detection & Response Platform**

SentinelX is a Java-first security monitoring project. It collects security events from applications you own, evaluates configurable detection rules, correlates suspicious activity, and helps analysts investigate incidents.

The project is built incrementally as a modular monolith. Detection decisions are made by deterministic Java logic; AI-assisted explanations are optional and never authoritative.

## Current status

**Phase 1 — Foundation in progress**

- [x] Repository and project structure
- [x] Spring Boot / Java 21 Maven foundation
- [x] Initial MySQL and Flyway schema
- [ ] Authentication and role-based authorization
- [ ] Event ingestion and detection pipeline
- [ ] Incident correlation and risk scoring
- [ ] Attack graph analysis
- [ ] Controlled response workflow
- [ ] React dashboard and simulator

## Technology

Java 21 · Spring Boot 3 · Maven · Spring Security · Spring Data JPA · MySQL 8 · Flyway · Redis (planned) · React (planned) · JUnit 5 · Mockito

## Local development

Requirements: JDK 21, Maven 3.9+, and MySQL 8.

Create a database named `sentinelx`, then configure:

- `DB_URL` (default: `jdbc:mysql://localhost:3306/sentinelx`)
- `DB_USERNAME` (default: `root`)
- `DB_PASSWORD` (your local database password)

Run:

```bash
cd backend
mvn spring-boot:run
```

API base path: `/api/v1`. Health endpoint: `/actuator/health`.

## Engineering principles

1. Collect only the minimum security telemetry needed.
2. Never store passwords, bearer tokens, cookies, or authorization headers in event metadata.
3. Treat event metadata and source IPs as untrusted input.
4. Keep detection explainable and testable.
5. Require authorization and audit trails for disruptive response actions.
6. Use synthetic events and systems you are authorized to test.

See [docs/architecture.md](docs/architecture.md) and [docs/threat-model.md](docs/threat-model.md).
