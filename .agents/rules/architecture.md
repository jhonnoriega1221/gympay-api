# Architecture & Package Structure

This project follows a hexagonal architecture organized by vertical **features** (`com.gympay.api.features.<feature>`) alongside a cross-cutting core package (`com.gympay.api.core`).

## Feature Structure (`features/<name>/`)
Each business domain (`tenant`, `plan`, `user`, `member`, `subscription`, `payment`) must be split into three layers:

1. **`domain/`**
   - JPA entities and repository interfaces (`JpaRepository`).
   - **Isolation Rule:** Must not import `org.springframework.web`, `jakarta.servlet`, or HTTP DTOs.
2. **`application/`**
   - Application services (`@Service`) encapsulating business logic and transaction boundaries (`@Transactional` / `@Transactional(readOnly = true)`).
   - Must accept `UUID tenantId` explicitly as a method parameter so tenant resolution can later migrate to headers (`X-Tenant-Id`) or JWT claims without rewriting business logic.
   - Must return output DTOs (`*Response`), never raw JPA entities.
3. **`infrastructure/`**
   - `controller/`: `@RestController` endpoints mapped under `/api/<plural-resource>`.
   - `dto/`: Input (`Create*Request`, `Update*Request`) and output (`*Response`) contracts.

## Cross-Cutting Core (`core/`)
- `core/exception/`:
  - `GlobalExceptionHandler`: Centralized `@RestControllerAdvice`.
  - `ApiErrorResponse`: Standardized JSON error contract across all HTTP error responses.
  - Reusable domain exceptions (`ResourceNotFoundException`, etc.).
- Must not contain logic coupled to any specific business feature.