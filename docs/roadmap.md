# Development Roadmap

## Foundation
- [x] Java 21 / Spring Boot Maven project
- [x] MySQL and Flyway baseline schema
- [x] JWT login and role-based request authorization
- [x] Account registration, current-user endpoint and validation
- [x] GitHub Actions test workflow

## Event collection
- [x] Security event ingestion endpoint
- [x] Event validation and metadata size limit
- [x] Paginated event listing
- [ ] Monitored application registration and per-application ingestion credentials
- [ ] Event idempotency and retention policy

## Detection and investigation
- [x] Sliding-window detection algorithm and unit tests
- [ ] Persist detection rules and matches
- [ ] Brute-force and authorization-failure rules
- [ ] Event correlation and incident lifecycle
- [ ] Behavior profiles and anomaly scoring
- [ ] Attack graph nodes, edges and BFS/DFS path analysis
- [ ] Explainable risk scoring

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
