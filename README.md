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

### How to Generate & Obtain `.env` Values

1. **Create a `.env` file from the template**
   - **Development:**
     - macOS / Linux: `cp deployment/dev/.env.example deployment/dev/.env`
     - Windows (PowerShell): `Copy-Item deployment/dev/.env.example deployment/dev/.env`
   - **Production:**
     - macOS / Linux: `cp deployment/prod/.env.example deployment/prod/.env`
     - Windows (PowerShell): `Copy-Item deployment/prod/.env.example deployment/prod/.env`

2. **Create or sign in to a Twilio account**
   - Go to [console.twilio.com](https://console.twilio.com) and sign in (or sign up for a free trial account).

3. **Get `TWILIO_ID` (Account SID) and `TWILIO_AUTH_TOKEN`**
   - Open the **Twilio Console Dashboard**.
   - Under the **Account Info** panel, copy:
     - **Account SID** (starts with `AC...`) → paste into `TWILIO_ID=<account-sid>`
     - **Auth Token** (click the eye icon or **Show** to reveal it) → paste into `TWILIO_AUTH_TOKEN=<auth-token>`
   - **Security tip:** Keep `TWILIO_AUTH_TOKEN` secret. Never commit `.env` to Git. For production, consider rotating tokens periodically via **Account** → **API keys & tokens**.

4. **Get `TWILIO_NUMBER` (Sender Phone Number)**
   - In the Twilio Console left sidebar, navigate to **Phone Numbers** → **Manage** → **Buy a number** (or **Active numbers** if you already own one).
   - Select a number that supports **SMS** capabilities and complete the setup.
     - *Trial accounts:* You can claim one free trial number directly from the dashboard (**Get a Twilio phone number**). Note that trial accounts can only send SMS to **Verified Caller IDs** (**Phone Numbers** → **Manage** → **Verified Caller IDs**).
   - Copy the number in **E.164 format** (with `+` and country code, no spaces or dashes, e.g., `+15551234567`) → paste into `TWILIO_NUMBER=+15551234567`.

5. **Set `PORT` and `LOG_LEVEL`**
   - **Development (`deployment/dev/.env`):** Keep `PORT=8090` and `LOG_LEVEL=DEBUG`.
   - **Production (`deployment/prod/.env`):** Keep `PORT=8091` (or change to another free host port) and `LOG_LEVEL=INFO`.

6. **Configure Docker Compose variables (Production only)**
   - **`UID` and `GID`:** Run the following on the deployment host and copy the printed numbers:
     ```bash
     id -u   # set as UID
     id -g   # set as GID
     ```
     *(On Windows/Docker Desktop, the defaults `UID=1000` and `GID=1000` work fine.)*
   - **`IMAGE_TAG`:** Keep `latest` to track the newest `main` build, or pin a specific tag if you push versioned tags.
   - **`CONTAINER_NAME` / `NETWORK_NAME`:** Keep defaults (`sms-sender-api`, `prod-ssa-network`) unless running multiple instances on the same host.
   - **`TZ`:** Set to your preferred IANA timezone (default: `Asia/Manila`).

7. **Verify no placeholder values remain**
   - Make sure none of `TWILIO_ID`, `TWILIO_AUTH_TOKEN`, or `TWILIO_NUMBER` still contain `<your-...>` placeholders.
   - Confirm `.env` is ignored by Git:
     ```bash
     git check-ignore -v deployment/dev/.env deployment/prod/.env
     ```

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
   curl http://localhost:8090/api/v2/ssa/actuator/health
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
   curl http://localhost:8091/api/v2/ssa/actuator/health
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
