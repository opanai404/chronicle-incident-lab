# Chronicle Incident Lab

Chronicle Incident Lab is a working prototype of an explainable incident timeline and postmortem workspace. It is built for SRE portfolio and interview discussion: seeded incidents, deterministic timeline analysis, REST APIs, Markdown export, and a static operations dashboard are all included in this repository.

This is not a production incident-management platform, and it does not claim any real adoption, customer usage, benchmark, or operational metric.

![Chronicle Incident Lab preview](assets/preview.svg)

## What Works

- Java 21 source target with Spring Boot `4.1.0` and Spring Framework 7 baseline dependencies.
- Maven `3.9.13` compatible build.
- Seeded incident and event data from `sample-data/incidents.json`.
- REST APIs for incident list/detail, deterministic summary, Markdown postmortem export, and health.
- Rule-based severity, cause, signal, and action summarizer that runs without an API key.
- Static dashboard at `/` with a dark SRE mission-control style, severity tokens, timeline, summary, and evidence panes.
- Optional Spring AI `2.0.0` Maven profile and adapter source set; the default app and tests do not require AI dependencies or credentials.
- Unit and Spring MVC integration tests.

## Quickstart

Prerequisites:

- Java 21 runtime or newer that can compile with `--release 21`.
- Maven 3.9.13.

Run the verified default checks:

```bash
mvn test
mvn package
```

Start the app:

```bash
java -jar target/chronicle-incident-lab-0.1.0-SNAPSHOT.jar
```

Open:

- Dashboard: `http://localhost:8080/`
- Health: `http://localhost:8080/api/health`
- Actuator health: `http://localhost:8080/actuator/health`
- Incidents: `http://localhost:8080/api/incidents`
- Example summary: `http://localhost:8080/api/incidents/INC-2026-0812-CHECKOUT/summary`
- Example Markdown export: `http://localhost:8080/api/incidents/INC-2026-0812-CHECKOUT/postmortem.md`

## Architecture

```mermaid
flowchart LR
    Browser[Static operations dashboard] --> Api[Spring Boot REST API]
    Api --> Catalog[IncidentCatalog]
    Api --> Summary[DeterministicIncidentSummarizer]
    Api --> Export[PostmortemService]
    Catalog --> Data[(sample-data/incidents.json)]
    Export --> OptionalAi[NarrativeEnhancer interface]
    OptionalAi -. spring-ai Maven profile .-> SpringAi[Spring AI 2.0 OpenAI adapter]
```

See [docs/architecture.md](docs/architecture.md) for implementation notes and extension points.

## API Surface

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/health` | App-level health payload with seeded incident count. |
| `GET` | `/actuator/health` | Spring Boot Actuator health endpoint. |
| `GET` | `/api/incidents` | List seeded incidents with status, severity, services, and event count. |
| `GET` | `/api/incidents/{incidentId}` | Return a full incident timeline. |
| `GET` | `/api/incidents/{incidentId}/summary` | Return deterministic severity/cause/signal/action summary. |
| `GET` | `/api/incidents/{incidentId}/postmortem.md` | Export a Markdown postmortem without rerunning any AI by default. |

## Optional AI Profile

Default startup and tests do not include Spring AI and do not need an API key.

The optional profile adds Spring AI `2.0.0` and compiles `src/spring-ai/java`, which contains `SpringAiNarrativeAdapter`. That adapter only activates when both the Maven profile and Spring profile/property are enabled.

```bash
mvn -Pspring-ai -DskipTests package
SPRING_PROFILES_ACTIVE=ai \
CHRONICLE_AI_ENABLED=true \
SPRING_AI_OPENAI_API_KEY=replace-with-your-key \
java -jar target/chronicle-incident-lab-0.1.0-SNAPSHOT.jar
```

The deterministic summary remains the source of truth. If the optional adapter is enabled, generated text is marked as optional AI narrative in the Markdown export and is instructed not to invent evidence.

## Demo Disclosure

All incidents, services, evidence links, and timelines are fictional sample data created to demonstrate the workflow. The dashboard is static HTML/CSS/JavaScript served by Spring Boot. There is no authentication, persistence, external pager integration, metrics backend, ticket-system integration, or live model call in the default app.

## Limitations

- In-memory sample data only; changes are not persisted.
- Deterministic rules are explainable heuristics, not a complete RCA engine.
- Evidence references are strings, not validated external links.
- No multi-user workflow, authorization, audit log, or approval state machine.
- The optional AI adapter is intentionally isolated from the default build path and requires separate credentials and configuration.

## Verified Commands

Local verification on 2026-08-13:

- `mvn test` completed with `BUILD SUCCESS`; results were `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`.
- `mvn package` completed with `BUILD SUCCESS`; results were `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`, and produced `target/chronicle-incident-lab-0.1.0-SNAPSHOT.jar`.
- `mvn -Pspring-ai -DskipTests package` completed with `BUILD SUCCESS`, confirming the optional Spring AI adapter source set compiles.

During tests, the current JDK emitted Mockito/Byte Buddy dynamic-agent warnings from the Spring Boot test stack. They did not fail the build.
