package dev.chroniclelab.incident;

import java.util.Optional;

public interface NarrativeEnhancer {

    Optional<String> enhance(Incident incident, IncidentSummary summary);
}
