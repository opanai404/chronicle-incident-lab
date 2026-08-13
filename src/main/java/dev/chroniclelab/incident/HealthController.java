package dev.chroniclelab.incident;

import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final IncidentCatalog incidentCatalog;

    public HealthController(IncidentCatalog incidentCatalog) {
        this.incidentCatalog = incidentCatalog;
    }

    @GetMapping
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "chronicle-incident-lab",
                "incidentCount", incidentCatalog.count(),
                "checkedAt", Instant.now().toString()
        );
    }
}
