package dev.chroniclelab.incident;

import java.time.Instant;
import java.util.List;

public record IncidentEvent(
        String id,
        Instant timestamp,
        Severity severity,
        EventType type,
        String service,
        String title,
        String detail,
        List<String> evidence
) {

    public IncidentEvent {
        evidence = evidence == null ? List.of() : List.copyOf(evidence);
    }
}
