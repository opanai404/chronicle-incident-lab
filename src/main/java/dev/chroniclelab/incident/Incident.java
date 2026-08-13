package dev.chroniclelab.incident;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public record Incident(
        String id,
        String title,
        Severity severity,
        String status,
        Instant startedAt,
        Instant resolvedAt,
        List<String> impactedServices,
        List<IncidentEvent> events
) {

    public Incident {
        impactedServices = impactedServices == null ? List.of() : List.copyOf(impactedServices);
        events = events == null
                ? List.of()
                : events.stream()
                        .sorted(Comparator.comparing(IncidentEvent::timestamp))
                        .toList();
    }

    public Severity maxSeverity() {
        return events.stream()
                .map(IncidentEvent::severity)
                .max(Comparator.comparingInt(Severity::rank))
                .orElse(severity);
    }

    public Duration duration() {
        Instant end = resolvedAt == null ? Instant.now() : resolvedAt;
        return Duration.between(startedAt, end);
    }
}
