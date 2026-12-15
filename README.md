# DevConnect API - Lab 01 (Group A)

Spring Boot 4 + Spring Data JPA + PostgreSQL. Developer and Project modules with DTOs at the API boundary.
Starter: `ayushsharmasst/DevConnect-2` (Group A). Package structure, entities and layering are retained.

> **Required Seed Data (run before testing or using Postman):**
> There is no skills endpoint in this lab; developers and projects reference skills by ID (`1`, `3`, etc.). After the app creates the tables on first startup, seed the `skills` table:
> ```sql
> INSERT INTO skills (name, category) VALUES
>   ('Java','Backend'), ('Spring Boot','Backend'), ('React','Frontend'), ('PostgreSQL','Database');
> ```

## Setup

1. Install Java 17+ and PostgreSQL.
2. Create the database and user:
   ```sql
   CREATE USER devconnect_a WITH PASSWORD '<your-password>';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```
3. Provide credentials through environment variables (nothing secret is committed):
   ```powershell
   $env:DB_PASSWORD = "<your-password>"
   # optional overrides: $env:DB_URL, $env:DB_USERNAME
   ```
   *(Note: the starter's local DB password remains in the starter's git history; this code reads `DB_PASSWORD` from the environment.)*
4. Run: `.\mvnw.cmd spring-boot:run` (tables are created by Hibernate `ddl-auto=update`), then execute the **Required Seed Data** SQL above.

## Endpoints

Base path `/api/v1`. Success: `200` (GET/PUT/PATCH), `201` (POST). Lists and searches return `200 []` when nothing matches.

| Method | Path | Purpose |
|---|---|---|
| POST | `/developers` | create developer |
| GET | `/developers` | list all |
| GET | `/developers/{id}` | get by id |
| PUT | `/developers/{id}` | full update |
| PATCH | `/developers/{id}` | partial update |
| GET | `/developers/search?skill=Java` | developers having the skill (case-insensitive) |
| POST | `/projects` | create project |
| GET | `/projects` | list all |
| GET | `/projects/{id}` | get by id |
| PUT | `/projects/{id}` | full update |
| PATCH | `/projects/{id}` | partial update |
| GET | `/projects/search?skill=Java` | projects whose tech stack has the skill |
| GET | `/projects/developers/{id}` | projects a developer owns or is a member of (404 if developer unknown) |

### Error Response Format

Errors (`400`, `404`, `409`) use Spring Boot's standard JSON error structure with `spring.web.error.include-message=always` enabled (no `@ControllerAdvice` is used; `404` and `409` are thrown as `ResponseStatusException` subclasses):

```json
{
  "timestamp": "2026-12-15T19:18:49.679Z",
  "status": 404,
  "error": "Not Found",
  "message": "Developer not found with id : 9999",
  "path": "/api/v1/developers/9999"
}
```

## DTO contracts

**Developer request** (create `POST`, full update `PUT`): `name`, `email`, `phoneNumber` (E.164, e.g. `+919876543210`),
`bio`, `yearsOfExperience` (0-60) are required; `githubUrl`, `linkedInUrl`, `skillIds` (list of existing skill IDs) optional.
Duplicate `email` or `phoneNumber` -> `409`.
- **PUT** replaces everything: omitted `githubUrl`/`linkedInUrl`/`skillIds` are cleared.
- **PATCH** (`PatchDeveloperRequestDTO`): all fields optional. **Omitted fields and explicit `null` both mean "leave unchanged"**
  (so optional URLs can only be cleared with PUT). `skillIds`, if present (even `[]`), replaces the skills.

**Developer response**: `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills` (names),
`activeProjectCount`, `createdAt`, `updatedAt`. `phoneNumber` is deliberately not returned.

**Project request**: create needs `projectTitle`, `description`, `ownerId`; optional `githubUrl`, `techStackIds`.
The owner is also stored as an `OWNER` project member. Same owner + same title (case-insensitive) -> `409`.
- **PUT**: `projectTitle`, `description` required; `githubUrl`, `techStackIds` cleared if omitted. Owner cannot be changed.
- **PATCH**: all optional; omitted/`null` = unchanged; `techStackIds` replaces the tech stack when present.

**Project response**: `id`, `projectTitle`, `description`, `githubUrl`, `owner` (`{id, name}` summary), `techStack` (skill names),
`memberCount`, `createdAt`.

IDs and timestamps are always server-controlled. Entities are never returned directly.

## Extras Beyond Lab Scope

- **Bean Validation (`spring-boot-starter-validation` + `@Valid`)**: kept on request DTOs and controller parameters (`400 Bad Request` on invalid input); PATCH DTOs omit `@NotNull`/`@NotBlank` so omitted or explicit `null` fields remain unchanged.

## Key implementation notes

- Repositories: derived queries (`existsByEmailOrPhoneNumber`, `existsBy...IdNot`, ...) and JPQL with bound parameters
  for skill search and projects-by-developer (`SELECT DISTINCT ... JOIN ...` so joins never produce duplicates).
- Update services use `saveAndFlush(...)` so `@PreUpdate` (`updatedAt`) executes before mapping the response DTO.
- Fixes made to the starter: `ProjectMember` used `@ManyToMany` instead of `@ManyToOne` (app could not start); JPQL
  `LOWER(s)` -> `LOWER(s.name)`; broken native query removed; `yearsOfExperience` was not saved on create;
  `getActiveProjectCount()` NPE; DB password removed from `application.properties`.

## Verification

| Check | Environment | Status | Notes |
|---|---|---|---|
| `.\mvnw.cmd clean compile` | Local copy (outside OneDrive) | PASS | 29 source files compiled |
| Automated API tests (`.\mvnw.cmd test`) | H2 in-memory DB | PASS | `DevConnectApiTests` + `DevConnectApplicationTests` (3/3) |
| Live HTTP calls (CRUD, PUT/PATCH, 404, 409, skill search, restart persistence) | H2 file DB | PASS | Verified `updatedAt` flush match, `404`/`409` messages, and data survival across restart |
| Postman collection (`postman/DevConnect-Lab01.postman_collection.json`) | — | Included | 31 requests with `pm.test` assertions and captured IDs (requires seeded skills) |
| Boot & HTTP checks against PostgreSQL | PostgreSQL (`localhost:5432`) | NOT RUN | No PostgreSQL instance available in the assistant's environment |

## Incomplete / not done

- Not run against a live PostgreSQL instance by the assistant's environment (none available); verified on H2 only. Run the app with `DB_PASSWORD` set and execute the Postman collection against PostgreSQL, then restart and re-run GETs to confirm persistence.
- No skills endpoint (out of scope); no pagination, auth or global exception handler (out of scope).
