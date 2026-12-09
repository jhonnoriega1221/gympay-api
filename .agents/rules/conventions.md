# Technical Conventions

## DTOs & Validation

- Implement all DTOs as Java 21 `record` types inside `infrastructure/dto/`.
- Place input validation annotations (`@NotNull`, `@NotBlank`, `@Positive`, `@Size`) on request `record` components and
  trigger them with `@Valid` on controller parameters.
- Include a static factory method `fromEntity(...)` on `*Response` records to map from domain entities.

## JPA Entities & Database

- **Primary Keys:** All tables use `UUID` primary keys.
- **Multi-tenancy:** Every gym-scoped entity must include `tenantId` (`UUID`, `nullable = false`).
- **Default Values:** Never rely solely on Hibernate's `@ColumnDefault` (which only affects DDL generation). Always
  initialize default values directly on the Java field or inside the constructor (e.g.,
  `private Boolean isActive = true;`) so Bean Validation succeeds before `persist`.
- **SQL Migrations:** Never modify already-applied migration files (e.g., `V1__init.sql`). Any schema change must be
  added as a new sequential migration (`V2__...sql`).
- **Timestamps:** Use `Instant` for audit and event timestamps (such as `createdAt`, `archivedAt`, or
  payment/subscription timestamps) to keep values normalized in UTC. Timezone handling belongs to `Tenant`
  configuration
  rather than per-timestamp offsets.

## Error Handling

- Throw `ResourceNotFoundException` from `application/` whenever an entity or `tenantId` does not exist
  (`404 Not Found`).
- Always handle `ErrorResponseException` in `GlobalExceptionHandler` so native Spring MVC HTTP status codes (`400`,
  `404`, `405`) are preserved inside `ApiErrorResponse`.
- Log any unhandled `500 Internal Server Error` exceptions using `@Slf4j`.

## OpenAPI Documentation

- Use `@Tag` on controllers and concise `@Operation` / `@Schema(example = ...)` annotations on key endpoints and DTO
  fields without cluttering the codebase.

## Localization & Strings

- Write all API error messages, exception details, log messages, and OpenAPI descriptions in English to keep the
  codebase consistent and facilitate future internationalization (i18n).

## Git & Conventional Commits

- Write all commit messages in English following the Conventional Commits specification
  (`<type>[optional scope]: <description>`), using lowercase imperative descriptions (e.g.,
  `feat(plan): add plan creation endpoint`, `fix(exception): return 400 on malformed request body`).