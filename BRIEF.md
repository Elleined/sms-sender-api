# BRIEF.md

## Purpose & Scope

`sms-sender-api` is a minimal Spring Boot REST microservice that sends SMS messages through the Twilio Java SDK. It exposes a single outbound send endpoint, Spring Boot Actuator health/info endpoints, and Springdoc OpenAPI/Swagger UI in development. It has no database and no authentication layer of its own.

## Core Flow & Endpoints

- **Base context path:** `/api/v2/ssa`
- **`POST /api/v2/ssa/send`** — Accepts a validated `SMSRequest` JSON payload (`receiverNumber`, `body`), delegates to `SMSService.send(...)`, calls Twilio `Message.creator(...)`, logs the delivery status, and returns a confirmation string.
- **`GET /api/v2/ssa/actuator/health`** — Exposed health check (with full details) used by Docker Compose and uptime monitoring.
- **`GET /api/v2/ssa/actuator/info`** — Read-only application info endpoint.

## Key Design Decisions

- **Zero-boilerplate Java 25:** No Lombok; uses Java records (`SMSRequest`), constructor injection, and compact `static void main(String[] args)`.
- **Virtual threads:** Enabled via `spring.threads.virtual.enabled=true` to avoid blocking platform threads on outbound Twilio HTTP calls.
- **Compile-time null safety:** Enforced with Error Prone + NullAway in JSpecify mode (`CheckSeverity.ERROR`) across `com.elleined`.
- **Hardened container runtime:** Production Docker Compose runs non-root with a read-only root filesystem, dropped Linux capabilities, `no-new-privileges`, `/tmp` tmpfs, resource limits, and JSON log rotation.

## Operations Snapshot

- **Dev:** Port `8090`, `LOG_LEVEL=DEBUG`, run `SMSSenderAPIApplication` from IDE with `deployment/dev/.env` loaded.
- **Prod:** Port `8091`, `LOG_LEVEL=INFO`, run via `deployment/prod/docker-compose.yml` with `deployment/prod/.env`.
- **Required env vars:** `TWILIO_ID`, `TWILIO_AUTH_TOKEN`, `TWILIO_NUMBER` (plus `PORT` in prod).
