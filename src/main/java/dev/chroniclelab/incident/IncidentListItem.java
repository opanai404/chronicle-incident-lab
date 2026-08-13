package dev.chroniclelab.incident;

import java.time.Instant;
import java.util.List;

public record IncidentListItem(
        String id,
        String title,
        Severity severity,
        String status,
        Instant startedAt,
        Instant resolvedAt,
        List<String> impactedServices,
        int eventCount
) {

    public static IncidentListItem from(Incident incident) {
        return new IncidentListItem(
                incident.id(),
                incident.title(),
                incident.maxSeverity(),
                incident.status(),
                incident.startedAt(),
                incident.resolvedAt(),
                incident.impactedServices(),
                incident.events().size()
        );
    }
}
