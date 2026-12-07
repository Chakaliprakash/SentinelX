# Development Roadmap

## Phase 1 — Foundation
- [x] Repository and project documentation
- [x] Java 21 / Spring Boot Maven project
- [x] MySQL and Flyway baseline schema
- [x] Initial security boundary and status endpoint
- [ ] Dashboard-user registration and authentication
- [ ] Role-based authorization tests

## Phase 2 — Event ingestion
- [ ] Monitored application registration
- [ ] Hashed ingestion credentials and rotation
- [ ] Validated event ingestion API
- [ ] Idempotency and event persistence
- [ ] Search, filters and pagination

## Phase 3 — Detection
- [ ] Rule model and rule evaluation interface
- [ ] Sliding-window request-rate detector
- [ ] Authentication failure detector
- [ ] Authorization violation detector
- [ ] Detection match persistence

## Phase 4 — Behavior and correlation
- [ ] Activity aggregates and baseline snapshots
- [ ] Statistical anomaly scoring
- [ ] Correlation windows and incident grouping

## Phase 5 — Attack graph and risk
- [ ] Typed graph nodes and edges
- [ ] BFS / DFS path discovery
- [ ] Weighted path risk
- [ ] Explainable incident risk score

## Phase 6 — Response
- [ ] Analyst approval workflow
- [ ] Session revocation adapter
- [ ] Idempotent action execution
- [ ] Append-only audit history

## Phase 7 — User experience
- [ ] React dashboard
- [ ] Incident timeline and evidence view
- [ ] Attack graph visualization
- [ ] Analytics and AI-assisted explanations

## Phase 8 — Quality and delivery
- [ ] Integration tests with Testcontainers
- [ ] Simulator scenarios and false-positive checks
- [ ] Docker Compose and CI
- [ ] Deployment and operating guide
