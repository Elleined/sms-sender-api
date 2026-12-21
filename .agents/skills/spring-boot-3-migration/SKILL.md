---
name: spring-boot-3-migration
description: Use when migrating a Maven-based Spring Boot 3.x project to Gradle (Groovy DSL), Java 25, and Spring Boot 3.5.x, or when troubleshooting Lombok, Gradle 9 test discovery, JAVA_HOME, or Docker issues during that migration.
---

# Spring Boot 3 Migration (Maven → Gradle Groovy DSL + Java 25)

## Overview

Convert a Maven-based Spring Boot 3.x project (typically Java 17/21) to **Gradle 9.x (Groovy DSL)**, **Java 25**, and **Spring Boot 3.5.x** as a stepping stone before upgrading to Spring Boot 4.x.

## Quick Reference

| Component | Target Version | Notes |
| --- | --- | --- |
| Java (Toolchain & Docker) | **25** | Use `eclipse-temurin:25-jdk-alpine` (build) and `eclipse-temurin:25-jre-alpine` (runtime) |
| Gradle Wrapper | **9.9.4+** | Gradle 9.1.0+ is required for Java 25 daemon and toolchain support; use Groovy DSL (`build.gradle`, `settings.gradle`) |
| Spring Boot | **3.5.16** | Final OSS patch of the 3.5 line; keeps `spring-boot-starter-web` (OSS EOL: June 2026) |
| Dependency Management | **1.1.7** | `id 'io.spring.dependency-management' version '1.1.7'` |
| Lombok | **1.18.48** | Minimum for Java 25 is `1.18.40`; older versions fail compilation |
| Error Prone Plugin | **4.4.0** | `id 'net.ltgt.errorprone' version '4.4.0'` with `error_prone_core:2.54.0` |
| NullAway | **0.14.4** | `com.uber.nullaway:nullaway:0.14.4` (JSpecify mode enabled, disabled on tests) |
| Springdoc OpenAPI | **2.8.x** (Boot 3.5) / **3.3.0** (Boot 4.x) | `3.3.0` requires Spring Boot 4.x; use `2.8.x` (e.g., `2.8.5`) on Spring Boot 3.5.x |

## Procedure

### 1. Audit the project and local environment
- Read `pom.xml`, `Dockerfile`, `.gitignore`, and check `src/test/` for whether `@Test` methods exist.
- Check `java -version`, `$env:JAVA_HOME`, and cached Gradle distributions (e.g., `~/.gradle/wrapper/dists`).
- Confirm `JAVA_HOME` points to the JDK root directory, **not** its `bin/` subdirectory.
- Confirm which dependencies should stay pinned vs. bumped.

### 2. Create Groovy DSL Gradle files
Create these at the repository root:

**`settings.gradle`**
```groovy
rootProject.name = '<artifactId>'
```

**`gradle.properties`**
```properties
org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8
```

**`build.gradle`** *(reference: [`build.gradle`](https://github.com/Elleined/file-server-api/blob/main/build.gradle) — keep Spring Boot `3.5.16` and `spring-boot-starter-web`, not Boot `4.x`'s `spring-boot-starter-webmvc`)*
```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.5.16'
    id 'io.spring.dependency-management' version '1.1.7'
    id 'net.ltgt.errorprone' version '4.4.0'
}

group = '<groupId>'
version = '<version>'
description = '<description>'

ext {
    lombokVersion = '1.18.48'
    // add project-specific library versions here
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

configurations {
    compileOnly {
        extendsFrom annotationProcessor
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    implementation 'org.springframework.boot:spring-boot-starter-web'
    // Spring Boot 3.5.x uses 2.8.x; upgrade to 3.3.0 only when moving to Spring Boot 4.x
    implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.5'

    compileOnly "org.projectlombok:lombok:${lombokVersion}"
    annotationProcessor "org.projectlombok:lombok:${lombokVersion}"

    errorprone "com.uber.nullaway:nullaway:0.14.4"
    errorprone "com.google.errorprone:error_prone_core:2.54.0"

    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

import net.ltgt.gradle.errorprone.CheckSeverity

tasks.withType(JavaCompile).configureEach {
    options.errorprone {
        check("NullAway", CheckSeverity.ERROR)
        option("NullAway:AnnotatedPackages", "<base-package>")
        option("NullAway:JSpecifyMode", "true")
    }
    // Include to disable NullAway on test code
    if (name.toLowerCase().contains("test")) {
        options.errorprone {
            disable("NullAway")
        }
    }
}

tasks.named('bootJar') {
    archiveFileName = "${project.name}.jar"
}

tasks.named('jar') {
    enabled = false
}

tasks.named('test') {
    useJUnitPlatform()
    // Include only if test sources exist with zero @Test methods (Gradle 9 default fails)
    failOnNoDiscoveredTests = false
}
```

Match `bootJar.archiveFileName` to Maven's `<finalName>.jar` (or default artifact name) and disable the plain `jar` task so `build/libs/` contains only the executable JAR.

### 3. Bootstrap the Gradle Wrapper
If `gradle` is not installed globally, reuse a cached Gradle 9.9.4 distribution under `~/.gradle/wrapper/dists` (or install/download one outside the repo) and generate the wrapper:

```powershell
<path-to-gradle>\bin\gradle.bat wrapper --gradle-version 9.9.4 --distribution-type bin --no-daemon
```

Commit `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, and `gradle/wrapper/gradle-wrapper.properties`.

### 4. Update `Dockerfile` and `.gitignore`
**`Dockerfile`**
```dockerfile
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle settings.gradle gradle.properties ./
COPY src ./src
RUN chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/<final-jar-name>.jar .
CMD ["java", "-jar", "<final-jar-name>.jar"]
```

**`.gitignore`**
Replace Maven-specific entries (`target/`, `!.mvn/wrapper/maven-wrapper.jar`) with:
```gitignore
.gradle/
build/
!gradle/wrapper/gradle-wrapper.jar
!**/src/main/**/build/
!**/src/test/**/build/
```

### 5. Verify before deleting Maven files
1. Confirm Gradle and JVM versions:
   ```powershell
   .\gradlew.bat --version
   ```
   Expect Gradle `9.9.4+` and JVM `25.x`.
2. Run a full clean build:
   ```powershell
   .\gradlew.bat clean build --no-daemon
   ```
3. Confirm `build/libs/` contains only `<final-jar-name>.jar`.

### 6. Remove Maven files
Only after `clean build` passes, delete `pom.xml`, `mvnw`, `mvnw.cmd`, and `.mvn/`.

### 7. Restructure deployment and CI files
1. Create a `deployment/` folder with `dev/` and `prod/` subfolders:
   - `deployment/dev/`: If a root `.env` file exists, create `deployment/dev/.env.example` with anonymized placeholder values.
   - `deployment/prod/`: If a root `.env` file exists, create `deployment/prod/.env.example` with anonymized placeholder values.
2. Delete `Jenkinsfile` from the repository root if present.
3. Create `.dockerignore` at the repository root following [`.dockerignore`](https://github.com/Elleined/file-server-api/blob/main/.dockerignore) (ignore everything except `!/build/libs/<final-jar-name>.jar`; ensure `Dockerfile` copies the pre-built JAR or adjust `.dockerignore` if using a multi-stage build).
4. Delete the root `.env` file only after confirming its anonymized `.env.example` copy exists in `deployment/dev/` or `deployment/prod/`.
5. Create `.github/workflows/ci.yml` following [`.github/workflows/ci.yml`](https://github.com/Elleined/file-server-api/blob/main/.github/workflows/ci.yml), updating the workflow name and Docker Hub image tag to match the current project name.
6. If `docker-compose.yml` exists at the repository root, move it to `deployment/prod/docker-compose.yml` and update it:
   - Remove the deprecated `version:` field.
   - Rename the service, image, container name, and network references to match the current project name.
   - Follow the production hardening structure from [`deployment/prod/docker-compose.yaml`](https://github.com/Elleined/file-server-api/blob/main/deployment/prod/docker-compose.yaml) (restart policy, non-root `user`, `read_only`, `no-new-privileges`, `cap_drop: ALL`, `tmpfs`, resource limits, log rotation, and actuator `healthcheck`), keeping only the environment variables and volumes that apply to the service.
7. Refactor `src/main/resources/application.properties` to match the repository's section structure and Boot 3.5.x actuator properties (`management.endpoints.access.default=read_only`, `${PORT:<default>}`, `${LOG_LEVEL:DEBUG}`), keeping only sections that apply to the service:
   - Without database: [`email-sender-api/src/main/resources/application.properties`](https://github.com/Elleined/email-sender-api/blob/main/src/main/resources/application.properties)
   - With database: [`philippine-location-api/src/main/resources/application.properties`](https://github.com/Elleined/philippine-location-api/blob/main/src/main/resources/application.properties)

## Source-Level Changes
- Remove the Lombok dependency from `build.gradle` (including `lombokVersion`, `compileOnly`, and `annotationProcessor` entries).
- Remove all Lombok imports, annotations, and usages inside `src/`.
- **Leave the resulting compile errors unfixed** — do not generate replacement boilerplate or refactor the affected classes.

## Common Gotchas

| Symptom | Cause | Fix |
| --- | --- | --- |
| `ERROR: JAVA_HOME is set to an invalid directory: ...\bin` | `JAVA_HOME` ends with `\bin` | Set `JAVA_HOME` to the JDK root directory |
| Lombok compilation error on Java 25 | Lombok `< 1.18.40` lacks Java 25 support | Upgrade Lombok to `1.18.48` in both `compileOnly` and `annotationProcessor` |
| `:test FAILED` — *did not discover any tests to execute* | Gradle 9 fails when test sources exist with no `@Test` methods | Set `failOnNoDiscoveredTests = false` in `tasks.named('test')` until real tests are added |
| `spring-boot-starter-webmvc` not found | That starter rename is Spring Boot **4.x** only | Keep `spring-boot-starter-web` on Spring Boot 3.5.x |
| Springdoc `3.3.0` crashes on startup | `springdoc-openapi` `3.x` requires Spring Boot **4.x** | Use `2.8.x` (e.g., `2.8.5`) on Spring Boot 3.5.x; switch to `3.3.0` after upgrading to Boot 4.x |
| Follow-up upgrade needed | Spring Boot 3.5.x OSS support ended June 2026 | Note this when reporting completion so the next step (Boot 4.x) is clear |
