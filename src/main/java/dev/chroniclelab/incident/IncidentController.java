package dev.chroniclelab.incident;

import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentCatalog incidentCatalog;
    private final DeterministicIncidentSummarizer summarizer;
    private final PostmortemService postmortemService;

    public IncidentController(
            IncidentCatalog incidentCatalog,
            DeterministicIncidentSummarizer summarizer,
            PostmortemService postmortemService
    ) {
        this.incidentCatalog = incidentCatalog;
        this.summarizer = summarizer;
        this.postmortemService = postmortemService;
    }

    @GetMapping
    public List<IncidentListItem> listIncidents() {
        return incidentCatalog.list();
    }

    @GetMapping("/{incidentId}")
    public Incident getIncident(@PathVariable String incidentId) {
        return incidentCatalog.get(incidentId);
    }

    @GetMapping("/{incidentId}/summary")
    public IncidentSummary getSummary(@PathVariable String incidentId) {
        return summarizer.summarize(incidentCatalog.get(incidentId));
    }

    @GetMapping(value = "/{incidentId}/postmortem.md", produces = "text/markdown;charset=UTF-8")
    public ResponseEntity<String> exportPostmortem(@PathVariable String incidentId) {
        Incident incident = incidentCatalog.get(incidentId);
        String filename = incident.id().toLowerCase() + "-postmortem.md";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/markdown;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(filename)
                        .build()
                        .toString())
                .body(postmortemService.exportMarkdown(incident));
    }
}
