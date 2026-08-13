package dev.chroniclelab.incident;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.json.JsonMapper;

class DeterministicIncidentSummarizerTest {

    private final DeterministicIncidentSummarizer summarizer = new DeterministicIncidentSummarizer();

    @Test
    void explainsDeploymentRelatedCheckoutIncident() throws Exception {
        Incident incident = catalog().get("INC-2026-0812-CHECKOUT");

        IncidentSummary summary = summarizer.summarize(incident);

        assertThat(summary.severity()).isEqualTo(Severity.CRITICAL);
        assertThat(summary.duration()).isEqualTo("1h 13m");
        assertThat(summary.probableCauses())
                .anyMatch(cause -> cause.contains("deployment regression"));
        assertThat(summary.recommendedActions())
                .anyMatch(action -> action.contains("release train"));
        assertThat(summary.confidence()).isEqualTo("high");
    }

    @Test
    void detectsCapacitySignalWithoutDeployment() throws Exception {
        Incident incident = catalog().get("INC-2026-0730-SEARCH");

        IncidentSummary summary = summarizer.summarize(incident);

        assertThat(summary.severity()).isEqualTo(Severity.MEDIUM);
        assertThat(summary.probableCauses())
                .anyMatch(cause -> cause.contains("saturation"));
    }

    private IncidentCatalog catalog() throws Exception {
        return new IncidentCatalog(
                JsonMapper.shared(),
                new ClassPathResource("sample-data/incidents.json")
        );
    }
}
