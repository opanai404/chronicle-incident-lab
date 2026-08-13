# Contributing

Thanks for improving Chronicle Incident Lab. This repository is a working prototype, so contributions should keep the demo easy to run and honest about its limits.

## Local Setup

```bash
mvn test
mvn package
java -jar target/chronicle-incident-lab-0.1.0-SNAPSHOT.jar
```

## Guidelines

- Keep default startup and tests credential-free.
- Do not make adoption, performance, security, reliability, or production-readiness claims unless they are backed by repository evidence.
- Prefer small changes with focused tests.
- Keep sample incidents fictional.
- Preserve the optional nature of Spring AI; default builds must not require an API key.
- Update README or docs when behavior, endpoints, or limitations change.

## Pull Request Checklist

- Tests pass with `mvn test`.
- The jar packages with `mvn package`.
- New APIs include a test or a documented reason they do not need one.
- Demo data remains fictional and clearly non-production.
- Security-sensitive changes update `SECURITY.md` if needed.
