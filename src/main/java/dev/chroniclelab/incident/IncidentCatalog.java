package dev.chroniclelab.incident;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class IncidentCatalog {

    private final Map<String, Incident> incidents;

    public IncidentCatalog(
            ObjectMapper objectMapper,
            @Value("${chronicle.data.location:classpath:/sample-data/incidents.json}") Resource incidentData
    ) throws IOException {
        try (InputStream inputStream = incidentData.getInputStream()) {
            IncidentData data = objectMapper.readValue(inputStream, IncidentData.class);
            LinkedHashMap<String, Incident> loaded = new LinkedHashMap<>();
            data.incidents().stream()
                    .sorted(Comparator.comparing(Incident::startedAt).reversed())
                    .forEach(incident -> loaded.put(incident.id(), incident));
            this.incidents = Collections.unmodifiableMap(loaded);
        }
    }

    public List<IncidentListItem> list() {
        return incidents.values().stream()
                .map(IncidentListItem::from)
                .toList();
    }

    public Incident get(String incidentId) {
        Incident incident = incidents.get(incidentId);
        if (incident == null) {
            throw new IncidentNotFoundException(incidentId);
        }
        return incident;
    }

    public int count() {
        return incidents.size();
    }

    private record IncidentData(List<Incident> incidents) {
    }
}
