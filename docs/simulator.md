# Event simulator

The simulator sends synthetic telemetry to a SentinelX instance. Use it only with an application and ingestion key that you control. It does not scan networks or contact third-party services.

## Requirements

- JDK 21
- SentinelX backend running locally
- A monitored application registered in SentinelX
- Its one-time ingestion key

Set the key in the terminal session. Do not put it in source code or commit it.

PowerShell:

```powershell
$env:SENTINELX_INGESTION_KEY = "sx_live_your_local_key"
```

From the repository root, compile and run a scenario:

```powershell
javac tools/EventSimulator.java
java -cp tools EventSimulator http://localhost:8080 demo-user normal
```

## Scenarios

| Scenario | Events | Expected result |
|---|---|---|
| `normal` | 21 minutes of steady API request history, then a normal minute | Establishes an actor baseline without a deliberate burst |
| `burst` | Same history, then 30 requests in one minute | Should create a behaviour anomaly after enough completed baseline samples |
| `brute-force` | Five failed logins from one source IP | Should trigger the configured failed-login burst rule |
| `login-sequence` | Three failed logins followed by a successful login for one actor | Should trigger the configured login-sequence rule |

The simulator prints the number of submitted events. Inspect alerts, behaviour anomalies, incidents and risk assessments in the dashboard or through the API.

## Notes

- The normal and burst scenarios use historical timestamps to build a repeatable sample window. The events are still submitted now.
- Login scenarios use current timestamps.
- Use a distinct actor ID when you want to keep separate demo histories.
- Synthetic telemetry is not a substitute for validating rules against real, authorized application logs.
