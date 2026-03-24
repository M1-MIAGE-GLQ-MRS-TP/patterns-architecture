# AGENTS.md

## Project Snapshot
- Tech stack: Spring Boot `4.0.4` + Maven wrapper (`mvnw`) + Java (configured as `25` in `pom.xml`).
- Root package: `fr.amu.univ.miage.m1.glq.mrs.bbom`.
- Entry point: `src/main/java/fr/amu/univ/miage/m1/glq/mrs/bbom/BbomApplication.java`.
- Current codebase is a bootstrap skeleton: no controllers, services, entities, repositories, or templates yet.

## Architecture and Data Flow (Current State)
- Runtime flow is only: JVM -> `BbomApplication.main(...)` -> `SpringApplication.run(...)` -> auto-configured Spring context.
- Context smoke test exists in `src/test/java/fr/amu/univ/miage/m1/glq/mrs/bbom/BbomApplicationTests.java` via `@SpringBootTest` + `contextLoads()`.
- `src/main/resources/application.properties` currently sets only `spring.application.name=bbom`.

## Dependencies and Integration Points
- Web MVC + Thymeleaf + JPA + H2 are already wired in `pom.xml` dependencies.
- Dev tooling: `spring-boot-devtools` (runtime optional), Lombok (optional + annotation processor).
- Test starters are split by concern (`...-data-jpa-test`, `...-thymeleaf-test`, `...-webmvc-test`) rather than a single umbrella starter.
- H2 console dependency is present (`spring-boot-h2console`), but no properties enabling console path are defined yet.

## Developer Workflows
- Preferred commands use the Maven wrapper from project root:
  - `./mvnw spring-boot:run`
  - `./mvnw test`
  - `./mvnw clean verify`
- Verified on 2026-03-24: `./mvnw -q test` fails with `release version 25 not supported` when local JDK does not support Java 25.
- Before coding features, confirm Java toolchain compatibility with `pom.xml` (`<java.version>25</java.version>`), or align this property with installed JDK.

## Conventions Observed in This Repo
- Keep Java sources under the existing package tree rooted at `fr.amu.univ.miage.m1.glq.mrs.bbom`.
- Keep runtime config in `src/main/resources/application.properties` (single-file config style at present).
- Keep tests mirrored under `src/test/java/...` with JUnit 5 + Spring test annotations.
- Static assets belong in `src/main/resources/static/`; server-rendered templates belong in `src/main/resources/templates/`.

## Practical Guidance for New Agent Changes
- When adding a feature, create the vertical slice explicitly (MVC controller, service, JPA model/repository, Thymeleaf view) because no baseline module pattern exists yet.
- Use `BbomApplicationTests` as the minimum health check, then add focused tests matching the starter used (MVC/JPA/Thymeleaf).
- If build errors appear early, check JDK version mismatch first before debugging Spring wiring.
- No repository-specific AI rules were found via the requested conventions glob search, so this file is the canonical agent guide for now.

