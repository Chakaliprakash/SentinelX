package com.sentinelx.attackgraph.service;

import java.util.*;

import org.springframework.stereotype.Component;

import com.sentinelx.attackgraph.dto.AttackGraphEdge;
import com.sentinelx.attackgraph.dto.AttackGraphNode;
import com.sentinelx.attackgraph.dto.AttackPathResponse;
import com.sentinelx.ingestion.model.SecurityEvent;

@Component
public class AttackPathAnalyzer {

    public AttackPathResponse analyze(Long applicationId, String actorId,
                                      String requestedEndpoint, List<SecurityEvent> events) {
        String actorNode = "actor:" + actorId;
        Map<String, AttackGraphNode> nodes = new LinkedHashMap<>();
        List<AttackGraphEdge> edges = new ArrayList<>();
        Map<String, List<String>> adjacency = new LinkedHashMap<>();

        addNode(nodes, actorNode, "ACTOR", actorId);

        for (SecurityEvent event : events) {
            String ipNode = nodeId("ip", event.getSourceIp());
            if (ipNode != null) {
                addNode(nodes, ipNode, "IP_ADDRESS", event.getSourceIp());
                addEdge(edges, adjacency, actorNode, ipNode, "OBSERVED_FROM", event);
            }

            String sessionNode = nodeId("session", event.getSessionReference());
            if (sessionNode != null) {
                addNode(nodes, sessionNode, "SESSION_REFERENCE",
                        shortReference(event.getSessionReference()));
                addEdge(edges, adjacency, actorNode, sessionNode, "USED_SESSION", event);
            }

            String endpoint = endpointLabel(event);
            String endpointNode = nodeId("endpoint", endpoint);
            if (endpointNode != null) {
                addNode(nodes, endpointNode, "ENDPOINT", endpoint);
                String source = sessionNode == null ? actorNode : sessionNode;
                addEdge(edges, adjacency, source, endpointNode, "ACCESSED_ENDPOINT", event);
            }
        }

        String target = requestedEndpoint == null || requestedEndpoint.isBlank()
                ? latestEndpoint(events)
                : nodeId("endpoint", normalizeTarget(requestedEndpoint));

        List<String> path = target == null ? List.of()
                : breadthFirstPath(adjacency, actorNode, target);

        String explanation = path.isEmpty()
                ? "No observed path to the requested endpoint was found in the selected event history."
                : "Shortest path through recorded telemetry. Every relationship is backed by an event; this does not prove exploitation or authorization.";

        return new AttackPathResponse(applicationId, actorId, requestedEndpoint,
                List.copyOf(nodes.values()), List.copyOf(edges), path, explanation);
    }

    private List<String> breadthFirstPath(Map<String, List<String>> graph,
                                          String start, String target) {
        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.remove();
            if (current.equals(target)) {
                return buildPath(previous, start, target);
            }
            for (String next : graph.getOrDefault(current, List.of())) {
                if (visited.add(next)) {
                    previous.put(next, current);
                    queue.add(next);
                }
            }
        }
        return List.of();
    }

    private List<String> buildPath(Map<String, String> previous,
                                   String start, String target) {
        LinkedList<String> path = new LinkedList<>();
        String current = target;
        while (current != null) {
            path.addFirst(current);
            if (current.equals(start)) return List.copyOf(path);
            current = previous.get(current);
        }
        return List.of();
    }

    private void addNode(Map<String, AttackGraphNode> nodes,
                         String id, String type, String label) {
        nodes.putIfAbsent(id, new AttackGraphNode(id, type, label));
    }

    private void addEdge(List<AttackGraphEdge> edges,
                         Map<String, List<String>> graph,
                         String from, String to, String relationship,
                         SecurityEvent event) {
        boolean duplicate = edges.stream().anyMatch(edge ->
                edge.from().equals(from) && edge.to().equals(to)
                        && edge.relationship().equals(relationship)
                        && Objects.equals(edge.eventId(), event.getId()));
        if (duplicate) return;

        edges.add(new AttackGraphEdge(from, to, relationship,
                event.getId(), event.getOccurredAt()));
        graph.computeIfAbsent(from, ignored -> new ArrayList<>()).add(to);
    }

    private String latestEndpoint(List<SecurityEvent> events) {
        return events.stream()
                .filter(event -> endpointLabel(event) != null)
                .max(Comparator.comparing(SecurityEvent::getOccurredAt))
                .map(this::endpointLabel)
                .map(value -> nodeId("endpoint", value))
                .orElse(null);
    }

    private String endpointLabel(SecurityEvent event) {
        if (event.getEndpoint() == null || event.getEndpoint().isBlank()) return null;
        String method = event.getHttpMethod() == null || event.getHttpMethod().isBlank()
                ? "HTTP" : event.getHttpMethod().toUpperCase(Locale.ROOT);
        return method + " " + event.getEndpoint().trim();
    }

    private String normalizeTarget(String target) {
        String value = target.trim();
        return value.contains(" ") ? value : "HTTP " + value;
    }

    private String nodeId(String type, String value) {
        return value == null || value.isBlank() ? null : type + ":" + value;
    }

    private String shortReference(String value) {
        return value.length() <= 12 ? value : value.substring(0, 8) + "…";
    }
}
