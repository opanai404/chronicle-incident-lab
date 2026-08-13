package dev.chroniclelab.incident;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PostmortemService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private final DeterministicIncidentSummarizer summarizer;
    private final List<NarrativeEnhancer> narrativeEnhancers;

    public PostmortemService(
            DeterministicIncidentSummarizer summarizer,
            List<NarrativeEnhancer> narrativeEnhancers
    ) {
        this.summarizer = summarizer;
        this.narrativeEnhancers = List.copyOf(narrativeEnhancers);
    }

    public String exportMarkdown(Incident incident) {
        IncidentSummary summary = summarizer.summarize(incident);
        Optional<String> enhancedNarrative = narrativeEnhancers.stream()
                .map(enhancer -> enhancer.enhance(incident, summary))
                .flatMap(Optional::stream)
                .findFirst();

        StringBuilder markdown = new StringBuilder();
        markdown.append("# Postmortem: ").append(plain(incident.title())).append("\n\n");
        markdown.append("- Incident ID: `").append(incident.id()).append("`\n");
        markdown.append("- Status: ").append(incident.status()).append("\n");
        markdown.append("- Severity: ").append(summary.severity().label()).append("\n");
        markdown.append("- Duration: ").append(summary.duration()).append("\n");
        markdown.append("- Impacted services: ").append(String.join(", ", incident.impactedServices())).append("\n\n");

        markdown.append("## Executive Summary\n\n");
        markdown.append(summary.executiveSummary()).append("\n\n");
        enhancedNarrative.ifPresent(narrative -> markdown.append("> Optional AI narrative: ")
                .append(plain(narrative))
                .append("\n\n"));

        markdown.append("## Timeline\n\n");
        for (IncidentEvent event : incident.events()) {
            markdown.append("- **")
                    .append(TIME_FORMATTER.format(event.timestamp().atOffset(ZoneOffset.UTC)))
                    .append("** `")
                    .append(event.severity().name())
                    .append("` ")
                    .append(plain(event.title()))
                    .append(" - ")
                    .append(plain(event.detail()))
                    .append("\n");
        }

        markdown.append("\n## Probable Causes\n\n");
        appendBullets(markdown, summary.probableCauses());
        markdown.append("\n## Contributing Signals\n\n");
        appendBullets(markdown, summary.contributingSignals());
        markdown.append("\n## Recommended Actions\n\n");
        appendBullets(markdown, summary.recommendedActions());

        markdown.append("\n## Evidence\n\n");
        for (IncidentEvent event : incident.events()) {
            if (!event.evidence().isEmpty()) {
                markdown.append("- ").append(plain(event.title())).append(": ")
                        .append(String.join(", ", event.evidence()))
                        .append("\n");
            }
        }

        markdown.append("\n## Generation Notes\n\n");
        markdown.append("- Default output is deterministic and generated without an API key.\n");
        markdown.append("- Optional Spring AI profile may add a clearly marked narrative, but it must not invent evidence.\n");
        markdown.append("- This prototype is for demo and interview discussion, not production incident governance.\n");

        return markdown.toString();
    }

    private void appendBullets(StringBuilder markdown, List<String> values) {
        for (String value : values) {
            markdown.append("- ").append(plain(value)).append("\n");
        }
    }

    private String plain(String value) {
        return value.replace('\n', ' ').replace('\r', ' ').trim();
    }
}
