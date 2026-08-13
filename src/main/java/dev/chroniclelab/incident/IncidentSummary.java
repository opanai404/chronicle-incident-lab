package dev.chroniclelab.incident;

import java.util.List;

public record IncidentSummary(
        String incidentId,
        Severity severity,
        String status,
        String duration,
        int eventCount,
        String executiveSummary,
        List<String> probableCauses,
        List<String> contributingSignals,
        List<String> recommendedActions,
        String confidence
) {

    public IncidentSummary {
        probableCauses = probableCauses == null ? List.of() : List.copyOf(probableCauses);
        contributingSignals = contributingSignals == null ? List.of() : List.copyOf(contributingSignals);
        recommendedActions = recommendedActions == null ? List.of() : List.copyOf(recommendedActions);
    }
}
