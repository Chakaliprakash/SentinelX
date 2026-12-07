# Development Roadmap

## Foundation
- [x] Java 21 / Spring Boot Maven project
- [x] MySQL and Flyway baseline schema
- [x] JWT login and role-based request authorization
- [x] Account registration, current-user endpoint and validation
- [x] Environment-based first-admin provisioning\n- [x] Admin-only user and role management with last-admin protection
- [x] GitHub Actions backend and frontend workflow

## Event collection
- [x] Monitored application registration
- [x] One-time application ingestion keys (hash stored at rest)
- [x] Application-key protected event ingestion
- [x] Event validation, metadata size limit and sensitive-key rejection
- [x] Paginated event listing
- [x] Optional per-application event idempotency keys
- [ ] Event retention policy

## Detection and investigation
- [x] Sliding-window detection algorithm and unit tests
- [x] Persistent failed-login burst rule
- [x] Failed-login then successful-login sequence detection
- [x] Deduplicated detection alerts
- [x] Alert listing and analyst status updates
- [x] Configurable detection rule management
- [x] Per-actor, per-application request-volume profiles
- [x] Minimum-sample Z-score anomaly scoring
- [x] Behaviour anomaly listing API
- [x] Group detection matches into active incidents by application and subject
- [x] Incident status workflow and status-change audit records
- [ ] Broader multi-actor incident correlation
- [x] Observed attack graph nodes and event-backed relationships
- [x] BFS shortest-path analysis over observed actor activity
- [ ] DFS exploration and multi-actor lateral movement analysis
- [x] Explainable weighted actor risk scoring API

## Response and dashboard
- [x] Analyst response request queue with admin approval/rejection
- [x] Audit trail for incident and response-request changes
- [ ] Safe response adapters (approval does not execute actions)
- [x] React dashboard for current backend workflows
- [x] Normal, burst, brute-force and login-sequence simulator scenarios
- [ ] Additional simulator scenarios and false-positive checks
- [ ] Optional Gemini incident explanations

## Delivery
- [x] MySQL schema integration test in CI
- [ ] Broader repository and API integration tests
- [ ] Docker Compose and CI database service documentation
- [ ] Deployment and operating guide
