# GymPay API — AI Agent Context

Multi-tenant REST API for gym management built with a feature-based hexagonal architecture.

## Tech Stack & Environment

- **Language / Framework:** Java 21, Spring Boot 4.1.1, Gradle
- **Database:** PostgreSQL 17 (Docker) + Spring Data JPA / Hibernate
- **Libraries & Docs:** Lombok, Jakarta Validation, `springdoc-openapi` (`/docs`)
- **Base Package:** `com.gympay.api`

## Key Commands

- Run application: `./gradlew bootRun`
- Run tests: `./gradlew test`
- Interactive API docs (while running): `http://localhost:8080/docs`

## Project Rules (Mandatory Reading)

Before creating, modifying, or refactoring any code, read and strictly follow the guidelines in `.agents/rules/`:

- `.agents/rules/architecture.md`: Package structure, layer boundaries, and multi-tenant design.
- `.agents/rules/conventions.md`: Standards for JPA entities, DTOs, validation, database migrations, and error handling.
- `.agents/rules/anti-patterns.md`: Known pitfalls and prohibited patterns in this repository.

## Communication

- Respond to the user in Spanish unless explicitly requested otherwise.