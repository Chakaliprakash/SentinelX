# Development Roadmap

## Foundation
- [x] Java 21 / Spring Boot Maven project
- [x] MySQL and Flyway baseline schema
- [x] JWT login and role-based request authorization
- [x] Account registration, current-user endpoint and validation
- [x] Environment-based first-admin provisioning
- [x] GitHub Actions test workflow

## Event collection
- [x] Monitored application registration
- [x] One-time application ingestion keys (hash stored at rest)
- [x] Application-key protected event ingestion
- [x] Event validation, metadata size limit and sensitive-key rejection
- [x] Paginated event listing
- [ ] Event idempotency and retention policy

## Detection and investigation
- [x] Sliding-window detection algorithm and unit tests
- [x] Persistent failed-login burst rule
- [x] Failed-login then successful-login sequence detection
- [x] Deduplicated detection alerts
- [x] Alert listing and analyst status updates
- [x] Per-actor, per-application request-volume profiles
- [x] Minimum-sample Z-score anomaly scoring
- [x] Behaviour anomaly listing API
- [ ] More detection rules and configurable rule management
- [ ] Incident lifecycle and multi-event correlation
- [x] Observed attack graph nodes and event-backed relationships
- [x] BFS shortest-path analysis over observed actor activity
- [ ] DFS exploration and multi-actor lateral movement analysis
- [x] Explainable weighted actor risk scoring API

## Response and dashboard
- [ ] Analyst approval workflow and audit history
- [ ] Safe response adapters
- [ ] React dashboard and event timeline
- [ ] Simulator scenarios and false-positive checks
- [ ] Optional Gemini incident explanations

## Delivery
- [ ] Integration tests with Testcontainers
- [ ] Docker Compose and CI database service
- [ ] Deployment and operating guide
