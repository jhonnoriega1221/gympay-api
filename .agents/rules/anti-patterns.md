# Anti-Patterns & Prohibited Practices

1. **Never use `@Controller` for REST endpoints:** Always use `@RestController`. Using `@Controller` makes Spring look
   for HTML views, breaks JSON serialization, and prevents `springdoc-openapi` from detecting endpoints.
2. **Never place DTOs or HTTP validations inside `domain/`:** Request and response `record` types belong exclusively in
   `infrastructure/dto/`.
3. **Never use Lombok `@Data` on JPA entities:** It breaks `equals`/`hashCode` with Hibernate proxies and can trigger
   unintended lazy loading. Use `@Getter`, explicit constructors, and targeted setters only where needed.
4. **Never create per-entity `NotFound` exceptions:** Avoid `PlanNotFoundException`, `MemberNotFoundException`, etc.
   Reuse `ResourceNotFoundException` with a descriptive message.
5. **Never catch generic `Exception.class` without covering `ErrorResponseException`:** Catching `Exception` broadly
   without explicitly handling `ErrorResponseException`, `HttpMessageNotReadableException`, and
   `MethodArgumentTypeMismatchException` turns standard `400` and `404` Spring errors into `500 Internal Server Error`.
6. **Never mutate or delete payment history:** In the `payment` feature, recorded payments are immutable (do not expose
   `PUT`, `PATCH`, or `DELETE` endpoints for payments).
7. **Never add role-specific domain columns to `users`:** Keep `users` strictly for authentication, identity, and
   access control (`email`, `password_hash`, `full_name`, `role`, `is_active`). If a role (such as `RECEPTIONIST` or
   `MEMBER`) requires domain attributes (e.g., shifts, commissions, phone, document number), store them in a
   dedicated profile table linked via `(tenant_id, user_id)` rather than adding nullable columns to `users`.