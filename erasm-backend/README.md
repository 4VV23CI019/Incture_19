# ERASM — Enterprise Resource Allocation & Skill Management System

Backend for the ERASM capstone spec: Spring Boot 3 + Java 17, layered architecture,
Spring Data JPA, Spring Security + JWT, SLF4J/Logback logging, JUnit 5 + Mockito.

## Package structure (why it's laid out this way)

```
com.erasm
├── ErasmApplication.java       # entry point, enables JPA auditing
├── config/                     # cross-cutting Spring config (Security, AuditorAware)
├── security/                   # JWT generation/validation, auth filter, UserDetailsService
├── entity/                     # JPA entities = the 10 required tables
├── repository/                 # Spring Data JPA interfaces, one per entity
├── dto/
│   ├── request/                # what the API accepts
│   └── response/                # what the API returns (never expose entities directly)
├── mapper/                     # entity <-> DTO conversion (kept in services here; split out if it grows)
├── service/                    # interfaces = the contract
│   └── impl/                   # implementation = business logic, @PreAuthorize, logging
├── controller/                 # thin REST layer, just delegates to services
├── exception/                  # custom exceptions + @RestControllerAdvice global handler
└── enums/                      # RoleName, SkillLevel, RequestStatus, AllocationStatus, ProjectStatus
```

**Why layered this way:** controllers stay thin (routing + status codes only), services hold
all business rules (validation, allocation math, logging, security checks), repositories are
pure data access. This keeps each module testable in isolation with Mockito — see
`AllocationServiceImplTest` for the pattern.

## What's implemented end-to-end

- **Auth**: register / login / logout, BCrypt password hashing, JWT issuance
- **Employee**: CRUD, add/update skills (Many-to-Many via `EmployeeSkill` join entity carrying level + years)
- **Skill**: CRUD (admin-only)
- **Project**: create/update/close/list/get
- **Allocation**: allocate/reallocate/release, **enforces the 100% cap** (Module 7's core rule),
  plus billable %/bench % calculations (Module 8)
- **Security**: stateless JWT filter, role-based `@PreAuthorize` on service methods, BCrypt, RBAC
- **Exception handling**: `@RestControllerAdvice` with custom exceptions, consistent JSON error shape
- **Logging**: SLF4J + Logback, separate console/rolling-file/error-file appenders, INFO/WARN/ERROR
  used exactly where the spec asks (login, project creation, allocation = INFO; invalid
  request/unauthorized = WARN; system/DB failure = ERROR) — and **passwords/tokens/PII are never logged**
- **Audit**: `BaseAuditEntity` + Spring Data JPA auditing auto-fills createdBy/modifiedBy/dates
  on every entity; `AuditLog` table + repository for a separate action trail if you want one
- **Tests**: sample Mockito unit test suite for the allocation business rule

## What you still need to build out

This gives you a compiling, coherent skeleton with the hardest parts (JWT, allocation math,
exception handling, logging config) done for real. You'll still want to:

1. **Module 5 (Resource Request) and Module 6 (Approval Workflow)**: entity + repository exist
   (`ResourceRequest`, `RequestStatus`), but the service/controller layer (submit → review →
   approve/reject transitions) isn't wired up yet — good next module to build using the
   `ProjectService`/`AllocationService` pattern as your template.
2. **Module 10 (Reports)**: skill report, utilization report, project allocation report —
   these are just repository queries + aggregation; add a `ReportService`.
3. **Mapper classes**: entity→DTO conversion currently lives inline in each service's
   `toResponse()` method. Fine at this size; consider MapStruct if it grows.
4. More unit tests to hit 80% coverage (only Allocation is covered here).
5. Swap H2 → MySQL: uncomment the MySQL block in `application.yml`, set `DB_USERNAME`/`DB_PASSWORD`,
   and run `db/schema.sql` against your MySQL instance.

## Running it

```bash
mvn spring-boot:run
```

Runs on `http://localhost:8080/api/v1` against an in-memory H2 database (auto-seeded with
roles + a few skills — see `db/schema.sql`). H2 console at `/h2-console` if enabled.

Try it:
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@erasm.com","password":"password123","fullName":"Admin User","roleName":"ADMIN"}'
```

## Git workflow (per spec)

Branches: `main`, `develop`, `feature/*`, `release/*`, `hotfix/*`
Commits: `feat: add login functionality`, `fix: resolve JWT validation issue`, etc.
