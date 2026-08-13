package dev.chroniclelab.incident;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DeterministicIncidentSummarizer {

    public IncidentSummary summarize(Incident incident) {
        List<IncidentEvent> events = incident.events();
        Severity severity = incident.maxSeverity();
        List<String> causes = probableCauses(events);
        List<String> signals = contributingSignals(events);
        List<String> actions = recommendedActions(severity, causes, events);
        String duration = durationLabel(incident.duration());
        String leadingCause = causes.getFirst();
        String firstAction = actions.getFirst();

        String executiveSummary = "%s reached %s severity across %d timeline events over %s. "
                .formatted(incident.title(), severity.label().toLowerCase(Locale.ROOT), events.size(), duration)
                + "The deterministic rules identify " + leadingCause
                + " as the leading cause pattern and recommend " + firstAction + ".";

        return new IncidentSummary(
                incident.id(),
                severity,
                incident.status(),
                duration,
                events.size(),
                executiveSummary,
                causes,
                signals,
                actions,
                confidence(causes, events)
        );
    }

    private List<String> probableCauses(List<IncidentEvent> events) {
        List<String> causes = new ArrayList<>();

        if (hasDeploymentCorrelation(events)) {
            causes.add("a recent deployment regression correlated with the first alert");
        }
        if (events.stream().anyMatch(event -> textContains(event, "queue", "saturat", "latency", "503", "worker"))) {
            causes.add("capacity or dependency saturation visible in metrics and event details");
        }
        if (events.stream().anyMatch(event -> event.type() == EventType.CUSTOMER_REPORT)) {
            causes.add("user-visible failures confirmed by customer or support reports");
        }
        if (causes.isEmpty()) {
            causes.add("an operational degradation pattern requiring deeper owner review");
        }

        return causes;
    }

    private List<String> contributingSignals(List<IncidentEvent> events) {
        Map<EventType, Long> counts = events.stream()
                .collect(Collectors.groupingBy(IncidentEvent::type, LinkedHashMap::new, Collectors.counting()));
        List<String> signals = new ArrayList<>();
        counts.forEach((type, count) -> signals.add(count + " " + label(type) + " event(s)"));

        long evidenceCount = events.stream().mapToLong(event -> event.evidence().size()).sum();
        if (evidenceCount > 0) {
            signals.add(evidenceCount + " linked evidence reference(s)");
        }
        return signals;
    }

    private List<String> recommendedActions(Severity severity, List<String> causes, List<IncidentEvent> events) {
        List<String> actions = new ArrayList<>();

        if (severity.rank() >= Severity.HIGH.rank()) {
            actions.add("keep incident command active until customer impact and rollback evidence are both confirmed");
        }
        if (causes.stream().anyMatch(cause -> cause.contains("deployment"))) {
            actions.add("hold the release train, compare canary headers against the prior stable build, and require regression coverage before redeploy");
        }
        if (causes.stream().anyMatch(cause -> cause.contains("saturation"))) {
            actions.add("add capacity guardrails and alert on saturation leading indicators before SLO burn begins");
        }
        if (events.stream().anyMatch(event -> event.type() == EventType.CUSTOMER_REPORT)) {
            actions.add("publish a customer-impact note with affected regions, mitigation time, and recovery confirmation");
        }
        if (actions.isEmpty()) {
            actions.add("assign an owner to validate the hypothesis and convert it into a dated corrective action");
        }

        return actions;
    }

    private boolean hasDeploymentCorrelation(List<IncidentEvent> events) {
        return events.stream()
                .filter(event -> event.type() == EventType.DEPLOYMENT)
                .findFirst()
                .flatMap(deployment -> events.stream()
                        .filter(event -> event.type() == EventType.ALERT
                                || event.type() == EventType.CUSTOMER_REPORT
                                || event.type() == EventType.METRIC)
                        .filter(event -> !event.timestamp().isBefore(deployment.timestamp()))
                        .filter(event -> ChronoUnit.MINUTES.between(deployment.timestamp(), event.timestamp()) <= 90)
                        .findFirst())
                .isPresent();
    }

    private boolean textContains(IncidentEvent event, String... tokens) {
        String text = (event.service() + " " + event.title() + " " + event.detail()).toLowerCase(Locale.ROOT);
        for (String token : tokens) {
            if (text.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private String durationLabel(Duration duration) {
        long minutes = duration.toMinutes();
        if (minutes < 60) {
            return minutes + "m";
        }
        return (minutes / 60) + "h " + (minutes % 60) + "m";
    }

    private String confidence(List<String> causes, List<IncidentEvent> events) {
        boolean hasEvidence = events.stream().anyMatch(event -> !event.evidence().isEmpty());
        boolean hasMitigation = events.stream().anyMatch(event -> event.type() == EventType.MITIGATION
                || event.type() == EventType.RECOVERY);
        if (hasEvidence && hasMitigation && causes.size() > 1) {
            return "high";
        }
        if (hasEvidence || hasMitigation) {
            return "medium";
        }
        return "low";
    }

    private String label(EventType type) {
        return type.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
