import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Sends synthetic request telemetry to a SentinelX instance.
 * Use only with a monitored application and ingestion key you control.
 */
public class EventSimulator {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static void main(String[] args) throws Exception {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        String actorId = args.length > 1 ? args[1] : "sim-user-01";
        String scenario = args.length > 2 ? args[2] : "normal";
        String ingestionKey = System.getenv("SENTINELX_INGESTION_KEY");

        if (ingestionKey == null || ingestionKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Set SENTINELX_INGESTION_KEY to the monitored application's ingestion key.");
        }
        if (!scenario.equals("normal") && !scenario.equals("burst")) {
            throw new IllegalArgumentException("Scenario must be normal or burst.");
        }

        Instant firstMinute = Instant.now().minus(Duration.ofMinutes(25))
                .truncatedTo(ChronoUnit.MINUTES);
        int sent = 0;

        // Build a steady 21-minute baseline with a small repeating variation.
        for (int minute = 0; minute <= 20; minute++) {
            Instant bucket = firstMinute.plus(Duration.ofMinutes(minute));
            int requests = 3 + minute % 3;
            for (int request = 0; request < requests; request++) {
                send(baseUrl, ingestionKey, actorId,
                        bucket.plusSeconds(10L + request), request);
                sent++;
            }
        }

        // The first event in this bucket closes the final baseline sample.
        Instant testBucket = firstMinute.plus(Duration.ofMinutes(21));
        int testRequests = scenario.equals("burst") ? 30 : 4;
        for (int request = 0; request < testRequests; request++) {
            send(baseUrl, ingestionKey, actorId,
                    testBucket.plusSeconds(10L + request), request);
            sent++;
        }

        System.out.printf("Sent %d synthetic API_REQUEST events for %s (%s scenario).%n",
                sent, actorId, scenario);
        System.out.println("Inspect /api/v1/behavior/anomalies and /api/v1/risk/actors/" + actorId);
    }

    private static void send(String baseUrl, String key, String actorId,
                             Instant occurredAt, int sequence) throws Exception {
        String sessionReference = "sim-session-" + actorId;
        String body = """
                {
                  "eventType": "API_REQUEST",
                  "actorId": "%s",
                  "sourceIp": "192.0.2.25",
                  "endpoint": "/api/dashboard",
                  "httpMethod": "GET",
                  "statusCode": 200,
                  "sessionId": "%s",
                  "occurredAt": "%s",
                  "metadata": {
                    "simulator": "sentinelx",
                    "sequence": %d
                  }
                }
                """.formatted(escape(actorId), escape(sessionReference),
                occurredAt.toString(), sequence);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl.replaceAll("/+$", "") + "/api/v1/events/ingest"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("X-SentinelX-Key", key)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = HTTP.send(request,
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Ingestion failed (" + response.statusCode()
                    + "): " + response.body());
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
