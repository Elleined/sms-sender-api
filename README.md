# SMS Sender API

A lightweight **Java 25** / **Spring Boot 3.5** REST API for sending SMS messages via the **Twilio SDK**.

## Tech Stack

- **Runtime:** Java 25 (Eclipse Temurin, Virtual Threads enabled)
- **Framework:** Spring Boot 3.5.16 (`spring-boot-starter-web`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`)
- **Build Tool:** Gradle 9.9.4 (Groovy DSL, via `./gradlew`)
- **Messaging SDK:** Twilio Java SDK 10.4.1
- **Static Analysis:** Error Prone 4.4.0 (`error_prone_core` 2.54.0) + NullAway 0.14.4 (JSpecify mode)
- **Containerization:** Docker & Docker Compose
- **CI/CD:** GitHub Actions & Dependabot

## Prerequisites

- **JDK 25** (for local development; `JAVA_HOME` pointing to the JDK root directory)
- **Docker** and **Docker Compose v2+** (for production deployment)
- **Git**
- A **Twilio** account with an Account SID, Auth Token, and sender phone number

*(Gradle does not need to be installed globally; use the bundled `./gradlew` / `.\gradlew.bat` wrapper.)*

## Project Structure

```text
sms-sender-api/
├── .github/
│   ├── dependabot.yml          # Weekly dependency update config
│   └── workflows/
│       └── ci.yml              # Build, test, and Docker Hub push workflow
├── deployment/
│   ├── dev/
│   │   └── .env.example        # Development environment template (.env is gitignored)
│   └── prod/
│       ├── .env.example        # Production environment template (.env is gitignored)
│       └── docker-compose.yml  # Hardened production Docker Compose stack
├── src/
│   └── main/
│       ├── java/com/elleined/smssenderapi/
│       │   ├── SMSSenderAPIApplication.java
│       │   ├── SMSController.java
│       │   ├── SMSRequest.java
│       │   └── SMSService.java
│       └── resources/
│           └── application.properties
├── build.gradle
├── settings.gradle
├── Dockerfile
├── .dockerignore
└── .gitignore
```

> Local `.env` files are gitignored. Always create them by copying the corresponding `.env.example` template.

## Configuration & Environment Variables

### Application Variables

| Variable | Description | Dev Default | Prod Example | Required |
| --- | --- | --- | --- | --- |
| `PORT` | HTTP server port | `8090` | `8091` | Yes (prod) |
| `LOG_LEVEL` | Log level for `com.elleined.smssenderapi` | `DEBUG` | `INFO` | No |
| `TWILIO_ID` | Twilio Account SID | — | `<your-twilio-account-sid>` | Yes |
| `TWILIO_AUTH_TOKEN` | Twilio Auth Token | — | `<your-twilio-auth-token>` | Yes |
| `TWILIO_NUMBER` | Twilio sender phone number (E.164 format) | — | `<your-twilio-phone-number>` | Yes |

### Docker Compose Variables (Production)

| Variable | Description | Default |
| --- | --- | --- |
| `IMAGE_TAG` | Docker image tag to pull from Docker Hub | `latest` |
| `CONTAINER_NAME` | Running container name | `sms-sender-api` |
| `NETWORK_NAME` | Docker bridge network name | `prod-ssa-network` |
| `TZ` | Container timezone | `Asia/Manila` |
| `UID` | Host user ID for non-root execution | `1000` |
| `GID` | Host group ID for non-root execution | `1000` |

## Setup & Running in Development Mode

1. Copy the development environment template:
   - **macOS / Linux:**
     ```bash
     cp deployment/dev/.env.example deployment/dev/.env
     ```
   - **Windows (PowerShell):**
     ```powershell
     Copy-Item deployment/dev/.env.example deployment/dev/.env
     ```
2. Fill in `TWILIO_ID`, `TWILIO_AUTH_TOKEN`, and `TWILIO_NUMBER` in `deployment/dev/.env`. (`PORT` defaults to `8090` and `LOG_LEVEL` defaults to `DEBUG`.)
3. Run `SMSSenderAPIApplication` from your IDE with `deployment/dev/.env` loaded in your Run Configuration environment variables.
4. Verify the service is healthy:
   ```bash
   curl http://localhost:8090/api/v1/tssa/actuator/health
   ```
   Expected response:
   ```json
   {"status":"UP"}
   ```

## Setup & Running in Production Mode (Docker)

1. Navigate to `deployment/prod` and copy the environment template:
   ```bash
   cd deployment/prod
   cp .env.example .env
   ```
2. Edit `deployment/prod/.env` and verify:
   - `PORT=8091`
   - `LOG_LEVEL=INFO`
   - `IMAGE_TAG=latest`
   - `TWILIO_ID`, `TWILIO_AUTH_TOKEN`, and `TWILIO_NUMBER` are set to valid production credentials
   - `UID` and `GID` match the host user (`id -u` and `id -g`) for running the read-only, non-root container
3. Pull the image and start the service:
   ```bash
   docker compose pull
   docker compose up -d
   ```
4. Check container status and logs:
   ```bash
   docker compose ps
   docker compose logs -f
   ```
5. Verify the production health check:
   ```bash
   curl http://localhost:8091/api/v1/tssa/actuator/health
   ```
   Expected response:
   ```json
   {"status":"UP"}
   ```

### Day-2 Operations

- **Stop the service:**
  ```bash
  docker compose down
  ```
- **Update to the latest image:**
  ```bash
  docker compose pull && docker compose up -d
  ```

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_sms-sender-api)](https://sonarcloud.io/summary/overall?id=Elleined_sms-sender-api)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_sms-sender-api&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_sms-sender-api)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_sms-sender-api&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_sms-sender-api)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_sms-sender-api&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_sms-sender-api)
