package dev.chroniclelab.incident;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.json.JsonMapper;

class PostmortemServiceTest {

    @Test
    void exportsMarkdownWithTimelineEvidenceAndDisclosure() throws Exception {
        Incident incident = new IncidentCatalog(
                JsonMapper.shared(),
                new ClassPathResource("sample-data/incidents.json")
        ).get("INC-2026-0812-CHECKOUT");
        PostmortemService service = new PostmortemService(new DeterministicIncidentSummarizer(), List.of());

        String markdown = service.exportMarkdown(incident);

        assertThat(markdown)
                .contains("# Postmortem: Checkout elevated payment failures")
                .contains("## Timeline")
                .contains("prometheus/checkout_payment_authorization_errors")
                .contains("Default output is deterministic and generated without an API key");
    }
}
