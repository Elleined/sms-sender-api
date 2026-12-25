# AGENTS.md

Operational guidance for AI coding agents working in `sms-sender-api`.

## Stack & Commands

- **Java:** 25 (Gradle toolchain, Eclipse Temurin, virtual threads enabled)
- **Spring Boot:** 4.2.0 (`webmvc`, `validation`, `actuator`, Springdoc OpenAPI `3.3.0`)
- **Build tool:** Gradle 9.9.4 (Groovy DSL)
- **Messaging:** Twilio Java SDK `10.9.2`
- **Static analysis:** Error Prone `4.4.0` (`error_prone_core:2.54.0`) + NullAway `0.14.4` (`JSpecifyMode=true`, `CheckSeverity.ERROR` on `com.elleined`, disabled on test tasks)

Build and verify:
- **macOS / Linux:** `./gradlew build --no-daemon`
- **Windows (PowerShell):** `.\gradlew.bat build --no-daemon`

Note: On Windows, `JAVA_HOME` must point to the JDK 25 root directory (not `\bin`).

## Architecture & Conventions

- Single flat feature package: `com.elleined.smssenderapi`
- No Lombok — write explicit constructors, getters, or Java `record`s.
- Use constructor injection (`SMSController` → `SMSService`).
- Request DTOs use Java records with Jakarta Bean Validation (`@Valid`, `@NotNull`).
- Do not add unused Spring properties (e.g., Eureka, Springdoc, datasource) without adding their corresponding dependencies.
- Keep context path `/api/v2/ssa` aligned across `src/main/resources/application.properties` and `deployment/prod/docker-compose.yml` healthcheck.

## Security & Environment Invariants

- Never commit `.env` files, Twilio credentials, or personal filesystem paths.
- Use `TWILIO_ID`, `TWILIO_AUTH_TOKEN`, and `TWILIO_NUMBER` everywhere (`.env.example`, `docker-compose.yml`, `application.properties`, `@Value`).
- Keep `deployment/prod/docker-compose.yml` hardened: non-root `user`, `read_only: true`, `no-new-privileges:true`, `cap_drop: ALL`, `tmpfs: /tmp:size=64m`, resource limits, log rotation, and loopback `wget -q -O /dev/null` healthcheck.

## Testing & Skills

- Tests use JUnit Platform (`useJUnitPlatform()`). Mock Twilio SDK calls rather than sending real SMS in unit/integration tests.
- NullAway is disabled for test compilation tasks.
- Companion skills live under `.agents/skills/`:
  - `code-review-improvements`
  - `java-junit`
  - `java-springboot`
  - `java-typescript-tests`
  - `spring-boot-testing`
  - `springboot-security`
