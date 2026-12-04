# LexPay Case Management API

REST API for the LexPay simple case-management system, built with Spring Boot and Maven.
This is the API-only rewrite of the original Laravel application; it does not include the
Laravel/Livewire web UI.

## Tech stack

- Java 21
- Spring Boot 3.4.5
  - Spring Web (REST)
  - Spring Data JPA (Hibernate)
  - Spring Security
  - Spring Validation
- Maven
- H2 (development, in-memory) and MySQL (runtime)
- JWT (HS256) implemented with the JDK (`javax.crypto` + `Base64`), no external token library

No Lombok, no JJWT, no springdoc/Swagger. Only Spring Boot starters and JDBC drivers are used.

## Requirements

- JDK 21
- Maven 3.9+
- MySQL 8 only if you use the `mysql` profile

## Build and run

```bash
# build
mvn clean package

# run the packaged jar (defaults to the h2 profile)
java -jar target/lexpay-case-management-api-1.0.0.jar

# or run from source
mvn spring-boot:run
```

Switch database profile:

```bash
# MySQL
java -jar target/lexpay-case-management-api-1.0.0.jar --spring.profiles.active=mysql
# or
SPRING_PROFILES_ACTIVE=mysql java -jar target/lexpay-case-management-api-1.0.0.jar
```

The API listens on `http://localhost:8080` by default. The H2 console is available at
`/h2-console` while the `h2` profile is active.

## Configuration

Configuration lives in `src/main/resources` as `.properties`:

- `application.properties` - common settings (server port, JWT, billing, seeding)
- `application-h2.properties` - H2 datasource (default profile)
- `application-mysql.properties` - MySQL datasource (`mysql` profile)

Environment variables (all optional, defaults shown):

| Variable | Default | Purpose |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | HTTP port |
| `JWT_SECRET` | dev secret | HMAC signing key |
| `JWT_EXPIRATION_SECONDS` | `86400` | Token lifetime |
| `APP_SEED_ENABLED` | `true` | Run the development data seeder |
| `DB_HOST` | `127.0.0.1` | MySQL host |
| `DB_PORT` | `3306` | MySQL port |
| `DB_DATABASE` | `lexpay` | MySQL database name |
| `DB_USERNAME` | `root` | MySQL user |
| `DB_PASSWORD` | empty | MySQL password |

Seeded development accounts (only when `app.seed.enabled=true`):

| Email | Password | Role |
| --- | --- | --- |
| `admin@lexpay.com` | `Admin@123` | Super admin |
| `wayne@lexpay.com` | `secret` | Firm admin |

Set `APP_SEED_ENABLED=false` outside development.

## Project structure

```
springboot-api/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/lexpay/api/
    │   ├── LexPayApiApplication.java        # Spring Boot entry point
    │   ├── bootstrap/
    │   │   └── DataSeeder.java              # Idempotent dev seed data (run on startup)
    │   ├── common/
    │   │   ├── ApiError.java                # Standard error body
    │   │   ├── GlobalExceptionHandler.java  # Maps exceptions to JSON errors
    │   │   ├── PageResponse.java            # Paged response wrapper
    │   │   ├── Paging.java                  # Page request helper
    │   │   └── exception/                   # BadRequest, Conflict, Forbidden, NotFound
    │   ├── config/
    │   │   └── SecurityConfig.java          # Stateless JWT security, CORS, password encoder
    │   ├── controller/                      # REST endpoints (12 controllers)
    │   │   ├── AuthController.java
    │   │   ├── BillController.java
    │   │   ├── CalendarController.java
    │   │   ├── ClientController.java
    │   │   ├── ClientTypeController.java
    │   │   ├── DashboardController.java
    │   │   ├── LawFirmController.java
    │   │   ├── LawyerController.java
    │   │   ├── ProfileController.java
    │   │   ├── TaskScaleController.java
    │   │   ├── TransactionController.java
    │   │   └── UserController.java
    │   ├── dto/                             # Request/response records, grouped by feature
    │   │   ├── AuthDtos.java
    │   │   ├── BillDtos.java
    │   │   ├── CalendarDtos.java
    │   │   ├── ClientDtos.java
    │   │   ├── ClientTypeDtos.java
    │   │   ├── DashboardDtos.java
    │   │   ├── LawFirmDtos.java
    │   │   ├── LawyerDtos.java
    │   │   ├── MessageResponse.java
    │   │   ├── Summaries.java
    │   │   ├── TaskScaleDtos.java
    │   │   ├── TransactionDtos.java
    │   │   └── UserDtos.java
    │   ├── entity/                          # JPA entities (source of truth for tables)
    │   │   ├── Bill.java
    │   │   ├── CalendarEvent.java
    │   │   ├── Client.java
    │   │   ├── ClientType.java
    │   │   ├── LawFirm.java
    │   │   ├── Lawyer.java
    │   │   ├── PasswordResetToken.java
    │   │   ├── SubTask.java
    │   │   ├── Task.java
    │   │   ├── TaskScale.java
    │   │   ├── Transaction.java
    │   │   ├── User.java
    │   │   └── enums/                       # BillStatus, EntityStatus, PaymentMethod,
    │   │                                    # TransactionStatus, UserRole, UserStatus
    │   ├── repository/                      # Spring Data JPA repositories (12)
    │   ├── security/
    │   │   ├── AppUserDetailsService.java   # Loads users for Spring Security
    │   │   ├── AuthUser.java                # UserDetails record
    │   │   ├── CurrentUser.java             # Authenticated-user helper
    │   │   ├── JwtAuthenticationFilter.java # Reads Bearer tokens
    │   │   └── JwtService.java              # JDK-based HS256 JWT create/validate
    │   └── service/                         # Business logic (13 services)
    │       ├── AuthService.java
    │       ├── BillService.java
    │       ├── CalendarService.java
    │       ├── ClientService.java
    │       ├── ClientTypeService.java
    │       ├── DashboardService.java
    │       ├── DtoMapper.java
    │       ├── LawFirmService.java
    │       ├── LawyerService.java
    │       ├── ProfileService.java
    │       ├── TaskScaleService.java
    │       ├── TransactionService.java
    │       └── UserService.java
    └── resources/
        ├── application.properties
        ├── application-h2.properties
        └── application-mysql.properties
```

## Entity to table mapping

Tables are generated by Hibernate from the `entity` package
(`spring.jpa.hibernate.ddl-auto=update`).

| Entity | Table |
| --- | --- |
| `User` | `users` |
| `LawFirm` | `law_firms` |
| `Client` | `clients` |
| `ClientType` | `client_types` |
| `Lawyer` | `lawyers` |
| `Bill` | `bills` |
| `Task` | `tasks` |
| `SubTask` | `sub_tasks` |
| `TaskScale` | `task_scales` |
| `Transaction` | `transactions` |
| `CalendarEvent` | `calenders` |
| `PasswordResetToken` | `password_resets` |

## API overview

All endpoints except `/api/auth/**` require `Authorization: Bearer <token>`.

| Area | Endpoints |
| --- | --- |
| Auth | `POST /api/auth/register`, `/login`, `/verify-email`, `/resend-verification`, `/forgot-password`, `/reset-password` |
| Bills | `GET/POST /api/bills`; `GET/PUT/DELETE /api/bills/{id}`; `PATCH /{id}/mark-paid`, `/{id}/send`; `POST /export`, `/preview`; `GET /next-case-number` |
| Calendar | `GET/POST /api/calendar/events`; `GET/PUT/DELETE /api/calendar/events/{id}`; `GET /api/calendar/bill-options` |
| Clients | `GET/POST /api/clients`; `GET/PUT/DELETE /api/clients/{id}`; `PATCH /{id}/toggle-status`; `GET /export` |
| Client types | `GET/POST /api/client-types`; `GET/PUT/DELETE /api/client-types/{id}` |
| Dashboard | `GET /api/dashboard`, `/api/dashboard/chart` |
| Law firms | `GET/POST /api/law-firms`; `GET/PUT/DELETE /api/law-firms/{id}` |
| Lawyers | `GET/POST /api/lawyers`; `GET/PUT/DELETE /api/lawyers/{id}` |
| Profile | `GET/PUT /api/profile` |
| Task scales | `GET /api/task-scales`, `/api/task-scales/{id}` |
| Transactions | `GET/POST /api/transactions`; `GET/PUT/DELETE /api/transactions/{id}`; `GET /bill-options` |
| Users | `GET/POST /api/users`; `GET/PUT/DELETE /api/users/{id}`; `POST /bulk` |

## Notes

- **Multi-tenancy**: records are scoped to the caller's law firm; super admins can access all firms.
- **Schema management**: Hibernate `ddl-auto=update` is convenient for development but not
  versioned. For production MySQL, prefer versioned SQL (`schema.sql`/`data.sql`) with
  `ddl-auto=validate`, or a migration tool such as Flyway.
- **Seeding**: `DataSeeder` inserts task scales, client types, a default law firm, and the demo
  users only when they are missing.
