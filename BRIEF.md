# BRIEF.md

## Purpose & Scope

`sms-sender-api` is a minimal Spring Boot REST microservice that sends SMS messages through the Twilio Java SDK. It exposes a single outbound send endpoint, Spring Boot Actuator health/info endpoints, and Springdoc OpenAPI/Swagger UI in development. It has no database and no authentication layer of its own.

## Core Flow & Endpoints

- **Base context path:** `/api/v2/ssa`
- **`POST /api/v2/ssa/send`** — Accepts a validated `SMSRequest` JSON payload (E.164 `receiverNumber`, non-blank `body`), delegates to async `SMSService.send(...)` using an injected `TwilioRestClient` to send via Twilio and log the message SID and status (without logging raw phone numbers), and returns HTTP `202 Accepted`.
- **`GET /api/v2/ssa/actuator/health`** — Exposed health check (`show-details` defaults to `always` in dev and `never` in prod via `HEALTH_SHOW_DETAILS`) used by Docker Compose and uptime monitoring.
- **`GET /api/v2/ssa/actuator/info`** — Read-only application info endpoint.

## Key Design Decisions

- **Zero-boilerplate Java 25:** No Lombok; uses Java records (`SMSRequest`), constructor injection, and explicit `public static void main(String[] args)`.
- **Virtual threads:** Enabled via `spring.threads.virtual.enabled=true` to avoid blocking platform threads on outbound Twilio HTTP calls.
- **Compile-time null safety:** Enforced with Error Prone + NullAway in JSpecify mode (`CheckSeverity.ERROR`) across `com.elleined`.
- **Hardened container runtime:** Production Docker Compose runs non-root with a read-only root filesystem, dropped Linux capabilities, `no-new-privileges`, `/tmp` tmpfs, resource limits, and JSON log rotation.
- **Network-level auth:** Because this service has no authentication layer of its own, protect `POST /api/v2/ssa/send` with an API gateway, reverse-proxy auth, rate limiting, or private network isolation in production.

## Operations Snapshot

- **Dev:** Port `8090`, `LOG_LEVEL=DEBUG`, run `SMSSenderAPIApplication` from IDE with `deployment/dev/.env` loaded.
- **Prod:** Port `8091`, `LOG_LEVEL=INFO`, run via `deployment/prod/docker-compose.yml` with `deployment/prod/.env`.
- **Required env vars:** `TWILIO_ID`, `TWILIO_AUTH_TOKEN`, `TWILIO_NUMBER` (plus `PORT` in prod).
