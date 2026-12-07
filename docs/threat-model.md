# SentinelX Threat Model

## Scope

The first release monitors applications the project owner controls or has explicit permission to test. Synthetic event generation is used for repeatable demonstrations.

## Assets

- SentinelX analyst accounts and credentials
- Application ingestion credentials
- Security event records and incident evidence
- Detection rules and behavioral profiles
- Response approval records

## Trust boundaries

1. Monitored application to event-ingestion API
2. Browser to analyst API
3. Backend to MySQL and Redis
4. Backend to optional external AI provider

## Initial threats and mitigations

| Threat | Mitigation |
| --- | --- |
| Forged event submissions | Per-application credentials, validation and rate limits |
| Credential leakage | Store hashes; rotate credentials; never log secrets |
| Event payload abuse | Request size limits, field validation and retention controls |
| Unauthorized incident access | Role-based authorization and ownership checks |
| Duplicate response execution | Idempotency keys and action state transitions |
| Prompt injection through event metadata | Treat metadata as untrusted; redact and constrain AI context |
| False positive response | Analyst approval and reversible actions where possible |

## Explicit non-goals

- Monitoring systems without authorization
- Offensive exploitation or persistence
- Autonomous destructive remediation
- Treating statistical anomalies as proof of malicious intent
