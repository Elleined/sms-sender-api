# BRIEF.md

## Purpose & Scope

`sms-sender-api` is a minimal Spring Boot REST microservice that sends SMS messages through the Twilio Java SDK. It exposes a single outbound send endpoint plus Spring Boot Actuator health/info endpoints. It has no database, no authentication layer of its own, and no OpenAPI/Swagger UI.

## Core Flow & Endpoints

- **Base context path:** `/api/v1/tssa`
- **`POST /api/v1/tssa/send`** — Accepts a validated `SMSRequest` JSON payload (`receiverNumber`, `body`), delegates to `SMSService.send(...)`, calls Twilio `Message.creator(...)`, logs the delivery status, and returns a confirmation string.
- **`GET /api/v1/tssa/actuator/health`** — Exposed health check (with full details) used by Docker Compose and uptime monitoring.
- **`GET /api/v1/tssa/actuator/info`** — Read-only application info endpoint.

## Key Design Decisions

- **Zero-boilerplate Java 25:** No Lombok; uses Java records (`SMSRequest`), constructor injection, and compact `static void main(String[] args)`.
- **Virtual threads:** Enabled via `spring.threads.virtual.enabled=true` to avoid blocking platform threads on outbound Twilio HTTP calls.
- **Compile-time null safety:** Enforced with Error Prone + NullAway in JSpecify mode (`CheckSeverity.ERROR`) across `com.elleined`.
- **Hardened container runtime:** Production Docker Compose runs non-root with a read-only root filesystem, dropped Linux capabilities, `no-new-privileges`, `/tmp` tmpfs, resource limits, and JSON log rotation.

## Operations Snapshot

- **Dev:** Port `8090`, `LOG_LEVEL=DEBUG`, run `SMSSenderAPIApplication` from IDE with `deployment/dev/.env` loaded.
- **Prod:** Port `8091`, `LOG_LEVEL=INFO`, run via `deployment/prod/docker-compose.yml` with `deployment/prod/.env`.
- **Required env vars:** `TWILIO_ID`, `TWILIO_AUTH_TOKEN`, `TWILIO_NUMBER` (plus `PORT` in prod).
- **Known gotcha:** `Dockerfile` is currently a multi-stage build that copies `gradlew`, `gradle/`, `build.gradle`, `settings.gradle`, `gradle.properties`, and `src/`, while `.dockerignore` excludes everything except `!/build/libs/sms-sender-api.jar` (align `Dockerfile` to copy the pre-built JAR before running `docker build` in CI).
