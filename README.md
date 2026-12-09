# GymPay API

API REST multi-tenant para la gestión de gimnasios (sedes, planes, usuarios, socios, suscripciones y pagos), construida con Java 21, Spring Boot y arquitectura hexagonal orientada a features.

---

## Stack Tecnológico

- **Lenguaje:** Java 21
- **Framework:** Spring Boot 4.1.1 (Spring Web MVC, Spring Data JPA, Jakarta Validation)
- **Build Tool:** Gradle (Wrapper incluido)
- **Base de datos:** PostgreSQL 17
- **Migraciones SQL:** Flyway
- **Utilidades y Documentación:** Lombok, `springdoc-openapi` (Swagger UI)
- **Testing:** JUnit 5, Spring Boot Test, Testcontainers (PostgreSQL 17), ArchUnit

---

## Requisitos Previos

- **JDK 21** instalado y configurado (`JAVA_HOME`)
- **Docker** / Docker Compose (para levantar PostgreSQL 17 en local y para ejecutar los tests con Testcontainers)
- Cliente SQL opcional (DBeaver, pgAdmin, etc.) para inspeccionar la base de datos

---

## Instalación y Ejecución Local

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd gympay-api
```

### 2. Configurar variables de entorno

Copia el archivo de ejemplo y ajusta los valores:

```bash
cp .env.example .env
```

```properties
POSTGRES_DB=gympay-bd
POSTGRES_USER=set_user
POSTGRES_PASSWORD=set_passw

DB_HOST=localhost
DB_PORT=5432
```

> El archivo `.env` es la única fuente de configuración local: lo consume tanto `docker-compose.yml` como `application.yaml` (vía `spring.config.import: optional:file:.env[.properties]`). **No lo subas al repositorio** (ya está en `.gitignore`).

### 3. Levantar PostgreSQL 17

```bash
docker compose up -d
```

Esto crea el contenedor `gympay-db` con la imagen `postgres:17`, expuesto únicamente en `127.0.0.1:5432`, y persiste los datos en el volumen `gympay-pgdata`.

Al iniciar la aplicación, Flyway ejecutará automáticamente las migraciones de `src/main/resources/db/migration/` (comenzando por `V1__init.sql`). Hibernate corre con `ddl-auto: validate`, por lo que el esquema debe venir siempre de las migraciones.

### 4. Ejecutar la aplicación

En Linux / macOS:

```bash
./gradlew bootRun
```

En Windows:

```powershell
.\gradlew bootRun
```

La API quedará disponible en `http://localhost:8080`.

### 5. Documentación de la API

Con la aplicación levantada, abre la documentación en:

```
http://localhost:8080/docs
```

### 6. Ejecutar los tests

```bash
./gradlew test
```

> Los tests de integración levantan un PostgreSQL 17 real vía Testcontainers, por lo que **Docker debe estar corriendo**.

---

## Arquitectura del Proyecto

Arquitectura hexagonal organizada por **features verticales**, separando la lógica de negocio de los detalles de transporte HTTP y persistencia. Paquete base: `com.gympay.api`.

```text
src/main/java/com/gympay/api/
├── core/                         # Componentes transversales (sin lógica de negocio)
│   └── exception/                # GlobalExceptionHandler, ApiErrorResponse, ResourceNotFoundException
└── features/                     # Dominios de negocio independientes
    └── <feature>/                # tenant, plan, user, member, subscription, payment
        ├── domain/               # Entidades JPA y repositorios (aislados de Spring Web)
        ├── application/          # Servicios @Service, lógica de negocio y transacciones
        └── infrastructure/       # Adaptadores de entrada/salida
```

### Reglas de cada capa

- **`domain/`**: entidades JPA y repositorios. Prohibido importar `org.springframework.web`, `jakarta.servlet` o DTOs HTTP.
- **`application/`**: servicios `@Service` con `@Transactional` / `@Transactional(readOnly = true)`. Reciben `UUID tenantId` explícito y devuelven DTOs `*Response`, nunca entidades JPA.
- **`infrastructure/`**: controladores REST mapeados bajo `/api/<plural>` y DTOs de entrada/salida.
- **`core/`**: solo piezas transversales; nada acoplado a un feature concreto.

---

## Modelo Multi-Tenant

Todas las entidades propias de un gimnasio están asociadas a un `tenant_id` (UUID) y las relaciones críticas se refuerzan con **FKs compuestas `(tenant_id, id)`** a nivel de base de datos, incluyendo las columnas `created_by`.

- **Estado actual:** el `tenantId` se recibe explícitamente por parámetro o en el payload y se pasa a la capa de aplicación.
- **Evolución planificada:** resolver el tenant desde cabeceras HTTP (`X-Tenant-Id`) o claims de JWT, sin modificar la lógica de negocio de los servicios.

### Reglas de negocio fijadas en `V1__init.sql`

- Toda venta es una **suscripción** (un período comprado). Una renovación es una **nueva fila**, nunca una actualización de la anterior.
- El `price` de la suscripción es el precio del plan **congelado al momento de la venta**.
- La venta se paga **completa** en el momento: suscripción y pago se crean en la misma transacción.
- Los pagos son **inmutables** (solo `INSERT`, garantizado por trigger en la BD).
- El dinero se maneja en **pesos enteros** (`BIGINT`), COP sin decimales.
- Las fechas de vigencia se calculan con la **zona horaria del tenant**, nunca con `CURRENT_DATE` del servidor.

---

## Endpoints Disponibles

| Método | Ruta                                   | Descripción                                          |
| ------ | -------------------------------------- | ---------------------------------------------------- |
| `POST` | `/api/plans`                           | Crea un plan para un tenant (`201 Created`)          |
| `GET`  | `/api/plans?tenantId={uuid}`           | Lista los planes activos del tenant                  |

### Ejemplo: crear un plan

```bash
curl -X POST http://localhost:8080/api/plans \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "00000000-0000-0000-0000-000000000000",
    "name": "Mensual",
    "price": 80000,
    "durationDays": 30
  }'
```

### Formato de error estándar

Todas las respuestas de error comparten el contrato `ApiErrorResponse`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/plans",
  "timestamp": "2026-01-01T12:00:00Z",
  "fieldErrors": {
    "name": "must not be blank"
  }
}
```

Códigos manejados: `400` (validación / request mal formado), `404` (`ResourceNotFoundException`), `405` y otros códigos nativos de Spring (vía `ErrorResponseException`), `409` (violaciones de integridad) y `500` (errores no controlados, registrados con `@Slf4j`).

---

## Convenciones de Desarrollo

- **Idioma del código:** clases, métodos, variables, mensajes de error de la API y descripciones OpenAPI se escriben en **inglés** para mantener consistencia y facilitar una futura internacionalización (i18n).
- **Commits:** en inglés, siguiendo [Conventional Commits](https://www.conventionalcommits.org/):

  ```text
  feat(plan): add plan creation endpoint
  fix(exception): return 400 on malformed request body
  chore(docs): add initial project readme
  ```

- **DTOs:** siempre `record` en `infrastructure/dto/`, con anotaciones de validación (`@NotNull`, `@NotBlank`, `@Positive`, `@Size`) y `@Valid` en el controlador. Cada `*Response` expone un factory `fromEntity(...)`.
- **Entidades JPA:** PK `UUID`, `tenantId` obligatorio en entidades por gimnasio, valores por defecto inicializados en Java (no solo con `@ColumnDefault`), Lombok `@Getter` + constructores explícitos. **Nunca `@Data`** en entidades (rompe `equals`/`hashCode` con proxies de Hibernate).
- **Migraciones:** nunca editar un archivo ya aplicado (`V1__init.sql`). Todo cambio de esquema va en una nueva migración secuencial (`V2__...sql`).
- **Errores:** lanzar `ResourceNotFoundException` desde `application/` (404) y reutilizarla con mensajes descriptivos; no crear excepciones `NotFound` por entidad. Mantener el manejo de `ErrorResponseException`, `HttpMessageNotReadableException` y `MethodArgumentTypeMismatchException` en `GlobalExceptionHandler`.
- **Pagos:** el historial es inmutable; no se exponen endpoints `PUT`, `PATCH` ni `DELETE` para `payment`.
- **REST:** siempre `@RestController` (nunca `@Controller` para endpoints REST).

Las reglas detalladas viven en `.agents/rules/`:

- `architecture.md`: estructura de paquetes, límites entre capas y diseño multi-tenant.
- `conventions.md`: estándares de DTOs, JPA, migraciones y manejo de errores.
- `anti-patterns.md`: prácticas prohibidas y errores conocidos.

---

## Colaboración con Agentes IA

Este repositorio incluye contexto estructurado para asistentes de programación con IA (OpenCode, Claude Code, Cursor, etc.):

- **`AGENTS.md`**: punto de entrada con stack, comandos y reglas generales.
- **`CLAUDE.md`**: importa `AGENTS.md` para Claude Code.
- **`.agents/rules/`**: reglas obligatorias de arquitectura, convenciones y anti-patrones.

Antes de generar o modificar código, el asistente debe leer `.agents/rules/` y respetar esas reglas.
