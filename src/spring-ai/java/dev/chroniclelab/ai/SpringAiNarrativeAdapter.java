package dev.chroniclelab.ai;

import dev.chroniclelab.incident.Incident;
import dev.chroniclelab.incident.IncidentEvent;
import dev.chroniclelab.incident.IncidentSummary;
import dev.chroniclelab.incident.NarrativeEnhancer;
import java.util.Optional;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("ai")
@ConditionalOnProperty(prefix = "chronicle.ai", name = "enabled", havingValue = "true")
public class SpringAiNarrativeAdapter implements NarrativeEnhancer {

    private final ChatClient chatClient;

    public SpringAiNarrativeAdapter(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public Optional<String> enhance(Incident incident, IncidentSummary summary) {
        String prompt = """
                Draft one concise SRE postmortem narrative paragraph using only the supplied facts.
                Incident: %s
                Deterministic summary: %s
                Timeline:
                %s
                """.formatted(incident.title(), summary.executiveSummary(), timeline(incident));

        String content = chatClient.prompt()
                .system("You write factual incident analysis. Never invent services, metrics, or evidence.")
                .user(prompt)
                .call()
                .content();

        if (content == null || content.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(content.trim());
    }

    private String timeline(Incident incident) {
        return incident.events().stream()
                .map(this::eventLine)
                .reduce((left, right) -> left + "\n" + right)
                .orElse("No events supplied.");
    }

    private String eventLine(IncidentEvent event) {
        return "- %s %s %s: %s".formatted(
                event.timestamp(),
                event.severity(),
                event.title(),
                event.detail()
        );
    }
}
