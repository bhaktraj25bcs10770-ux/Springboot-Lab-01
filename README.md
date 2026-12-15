# DevConnect API - Lab 01 (Group A)

Spring Boot 4 + Spring Data JPA + PostgreSQL. Developer and Project modules with DTOs at the API boundary.
Starter: `ayushsharmasst/DevConnect-2` (Group A). Package structure, entities and layering are retained.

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
4. Run: `.\mvnw.cmd spring-boot:run` (tables are created by Hibernate `ddl-auto=update`).
5. Seed some skills (there is no skills endpoint in this lab; developers/projects reference skills by ID):
   ```sql
   INSERT INTO skills (name, category) VALUES
     ('Java','Backend'), ('Spring Boot','Backend'), ('React','Frontend'), ('PostgreSQL','Database');
   ```

## Endpoints

Base path `/api/v1`. Success: 200 (GET/PUT/PATCH), 201 (POST). Errors: 404 unknown id (developer, project, owner, skill),
409 duplicate. Lists and searches return `200 []` when nothing matches.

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

## DTO contracts

**Developer request** (create `POST`, full update `PUT`): `name`, `email`, `phoneNumber` (E.164, e.g. `+919876543210`),
`bio`, `yearsOfExperience` (0-60) are required; `githubUrl`, `linkedInUrl`, `skillIds` (list of existing skill IDs) optional.
Duplicate `email` or `phoneNumber` -> 409. 
- **PUT** replaces everything: omitted `githubUrl`/`linkedInUrl`/`skillIds` are cleared.
- **PATCH** (`PatchDeveloperRequestDTO`): all fields optional. **Omitted fields and explicit `null` both mean "leave unchanged"**
  (so optional URLs can only be cleared with PUT). `skillIds`, if present (even `[]`), replaces the skills.

**Developer response**: `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills` (names),
`activeProjectCount`, `createdAt`, `updatedAt`. `phoneNumber` is deliberately not returned.

**Project request**: create needs `projectTitle`, `description`, `ownerId`; optional `githubUrl`, `techStackIds`.
The owner is also stored as an `OWNER` project member. Same owner + same title (case-insensitive) -> 409.
- **PUT**: `projectTitle`, `description` required; `githubUrl`, `techStackIds` cleared if omitted. Owner cannot be changed.
- **PATCH**: all optional; omitted/`null` = unchanged; `techStackIds` replaces the tech stack when present.

**Project response**: `id`, `projectTitle`, `description`, `githubUrl`, `owner` (`{id, name}` summary), `techStack` (skill names),
`memberCount`, `createdAt`.

IDs and timestamps are always server-controlled. Entities are never returned directly.

## Key implementation notes

- Repositories: derived queries (`existsByEmailOrPhoneNumber`, `existsBy...IdNot`, ...) and JPQL with bound parameters
  for skill search and projects-by-developer (`SELECT DISTINCT ... JOIN ...` so joins never produce duplicates).
- Fixes made to the starter: `ProjectMember` used `@ManyToMany` instead of `@ManyToOne` (app could not start); JPQL
  `LOWER(s)` -> `LOWER(s.name)`; broken native query removed; `yearsOfExperience` was not saved on create;
  `getActiveProjectCount()` NPE; DB password removed from `application.properties`.

## Checks performed

Automated (`.\mvnw.cmd test`, H2 in-memory DB, `DevConnectApiTests`): create + retrieve, list, PUT, PATCH (untouched fields
unchanged, `null` ignored), matching / non-matching skill search for both modules, projects by developer (owner with project,
developer without, unknown developer), unknown IDs (404), duplicate email / project title (409), unknown owner (404).
Manual Postman checklist: `postman/DevConnect-Lab01.postman_collection.json` (run against PostgreSQL after seeding skills;
also restart the app and re-run the GETs to confirm persistence).

## Incomplete / not done

- Not run against a live PostgreSQL instance by the assistant's environment (none available); verified on H2 only.
  See "Checks performed" - repeat the manual restart-persistence check on your machine.
- No skills endpoint (out of scope); no pagination, auth or global exception handler (out of scope).
