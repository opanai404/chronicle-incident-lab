# Security Policy

## Supported Versions

This project is a portfolio prototype. Only the current `main` branch is expected to receive fixes.

## Reporting a Vulnerability

If you find a vulnerability, open a private report through the hosting platform when available, or contact the repository owner directly. Do not publish exploit details before the maintainer has had a reasonable chance to respond.

Please include:

- affected commit or version;
- reproduction steps;
- expected and actual impact;
- any relevant logs, requests, or screenshots with secrets removed.

## Prototype Security Limits

The default app has no authentication, authorization, persistence, rate limiting, tenant isolation, or external evidence validation. It should not be deployed with real incident data without adding those controls.

Never commit API keys, pager tokens, log exports containing personal data, or customer incident material to this repository.
