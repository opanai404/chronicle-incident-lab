# Architecture

Chronicle Incident Lab is a small vertical slice around incident explainability. The current implementation optimizes for a complete local demo rather than production scale.

## Runtime Shape

```mermaid
flowchart TB
    Static[Static dashboard<br/>src/main/resources/static] --> Rest[IncidentController]
    Rest --> Catalog[IncidentCatalog]
    Rest --> Summarizer[DeterministicIncidentSummarizer]
    Rest --> Markdown[PostmortemService]
    Catalog --> Json[(sample-data/incidents.json)]
    Markdown --> Enhancer[NarrativeEnhancer list]
    Enhancer -. optional profile .-> Ai[SpringAiNarrativeAdapter]
```

## Components

`IncidentCatalog` loads `sample-data/incidents.json` through the Spring-managed Jackson 3 mapper and exposes immutable in-memory incident data. The Maven resource configuration packages the root `sample-data` directory into the application jar.

`DeterministicIncidentSummarizer` produces the explainable summary. Its rules are intentionally transparent:

- deployment events followed by alert, metric, or customer-report events within 90 minutes produce a deployment-regression hypothesis;
- text signals such as queue, saturation, latency, worker, or 503 produce a capacity/dependency-saturation hypothesis;
- customer-report events produce an explicit user-impact signal;
- severity and event evidence influence the confidence label.

`PostmortemService` renders Markdown with incident metadata, executive summary, timeline, probable causes, contributing signals, recommended actions, evidence, and generation notes. Optional AI text, when enabled, is clearly marked and appended after the deterministic summary.

`IncidentController` exposes the REST API under `/api/incidents`. `HealthController` exposes `/api/health`; Spring Boot Actuator also exposes `/actuator/health`.

The dashboard is served from `src/main/resources/static`. It fetches the same REST APIs used by tests and renders the selected incident without external JavaScript or CSS dependencies.

## Optional Spring AI Adapter

The default Maven source set does not compile any Spring AI imports. The `spring-ai` Maven profile imports the Spring AI `2.0.0` BOM, adds `spring-ai-starter-model-openai`, and adds `src/spring-ai/java` as an extra source directory.

`SpringAiNarrativeAdapter` implements the `NarrativeEnhancer` interface. It is guarded by:

- Maven profile: `-Pspring-ai`;
- Spring profile: `SPRING_PROFILES_ACTIVE=ai`;
- property: `CHRONICLE_AI_ENABLED=true`;
- provider credentials, for example `SPRING_AI_OPENAI_API_KEY`.

This keeps default startup and tests deterministic and credential-free.

## Data Model

`Incident` contains metadata, impacted services, and sorted `IncidentEvent` records. `IncidentEvent` carries timestamp, severity, type, service, title, detail, and evidence references. `IncidentSummary` is a REST-facing DTO for deterministic output.

The model is intentionally compact so the repo remains readable as a portfolio project. A production system would separate incident state transitions, participant roles, evidence objects, remediation ownership, and audit events.

## Extension Points

- Replace `IncidentCatalog` with persistence once mutation is needed.
- Add evidence resolvers that validate dashboards, logs, traces, ticket URLs, or object storage paths.
- Add signed Markdown or PDF exports for formal incident-review workflows.
- Add a richer rules engine if summaries need explicit policy versioning.
- Extend the optional AI adapter with retrieval over runbooks after the deterministic summary is stable.
