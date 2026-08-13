# Placement Management System

A backend REST API for managing college placement activities — students, companies, job postings, applications, interviews, and final placement records. Built with Spring Boot, Spring Data JPA/Hibernate, and MySQL, following a strict layered architecture.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2.5 |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8 |
| Build Tool | Maven |
| Validation | Jakarta Bean Validation |
| API Docs | springdoc-openapi (Swagger UI) |
| Boilerplate | Lombok |

## Architecture

```
Client → REST Controller → DTO → Service Layer → Repository Layer → Hibernate/JPA → MySQL
```

- **Controller** — handles HTTP requests, delegates to services, never contains business logic.
- **Service** — business rules, validation, orchestration; talks to repositories via entities.
- **Repository** — Spring Data JPA interfaces; no manual SQL except where derived queries fall short.
- **DTOs** — request DTOs validate input; response DTOs shape output (never expose entities directly).
- **GlobalExceptionHandler** — `@RestControllerAdvice` maps custom exceptions to consistent JSON error responses.

## Modules

| Module | Controller | Base Path |
|---|---|---|
| Student Management | `StudentController` | `/api/students` |
| Company Management | `CompanyController` | `/api/companies` |
| Job Management | `JobController` | `/api/jobs` |
| Application Management | `ApplicationController` | `/api/applications` |
| Interview Management | `InterviewController` | `/api/interviews` |
| Placement Management | `PlacementController` | `/api/placements` |
| Dashboard & Reports | `DashboardController` | `/api/dashboard` |

## Entity Relationships

```mermaid
erDiagram
    COMPANY ||--o{ JOB : posts
    STUDENT ||--o{ APPLICATION : submits
    JOB ||--o{ APPLICATION : receives
    APPLICATION ||--o{ INTERVIEW : has
    STUDENT ||--o| PLACEMENT : results_in
    COMPANY ||--o{ PLACEMENT : offers
    JOB ||--o{ PLACEMENT : leads_to
    STUDENT }o--o{ SKILL : has

    STUDENT {
        Long id PK
        String name
        String email UK
        String branch
        Double cgpa
        Boolean active
    }
    COMPANY {
        Long id PK
        String name UK
        CompanyStatus status
    }
    JOB {
        Long id PK
        String title
        Long company_id FK
        Double minCgpa
        Double packageOffered
        Boolean active
    }
    APPLICATION {
        Long id PK
        Long student_id FK
        Long job_id FK
        ApplicationStatus status
    }
    INTERVIEW {
        Long id PK
        Long application_id FK
        Integer roundNumber
        InterviewResult result
    }
    PLACEMENT {
        Long id PK
        Long student_id FK
        Long company_id FK
        Long job_id FK
        PlacementStatus status
    }
```

## Business Rules Enforced

- A student **cannot apply twice** for the same job (`ApplicationAlreadyExistsException` → 409).
- Applying is blocked if the job is inactive, past its deadline, the student's CGPA is below `minCgpa`, or the student's branch isn't in `eligibleBranches` (`StudentNotEligibleException` → 400).
- A **placement can only be created from a `SELECTED` application**, and each student can have at most one placement record (`InvalidRequestException` / `DuplicateResourceException`).
- All `POST`/`PUT` request bodies are validated with Jakarta Bean Validation; failures return a 400 with a field-level error list.

## Getting Started

### 1. Prerequisites
- JDK 21+
- Maven 3.8+
- MySQL 8 running locally (or update the datasource URL for a remote instance)

### 2. Configure the database
Set the datasource environment variables before starting the application. `DB_PASSWORD` has no committed default:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/placement_management"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-password"
$env:JWT_SECRET="replace-with-a-long-random-secret-of-at-least-32-bytes"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="choose-a-strong-admin-password"
```

For local development, Hibernate updates the schema by default. Override this with `JPA_DDL_AUTO=validate` in production and manage schema changes with a migration tool. SQL logging is disabled unless `JPA_SHOW_SQL=true` is set.

### 3. Run the application
```bash
mvn clean install
mvn spring-boot:run
```
The API starts on **http://localhost:8080**.

The browser frontend is available at **http://localhost:8080/**. Student and company users can register there. An initial admin is created only when `ADMIN_USERNAME` and `ADMIN_PASSWORD` are supplied.

### Run with Docker

Set secure values in your shell, then start the complete application and MySQL stack:

```powershell
$env:DB_PASSWORD="choose-a-database-password"
$env:MYSQL_ROOT_PASSWORD="choose-a-root-password"
$env:JWT_SECRET="replace-with-a-long-random-secret-of-at-least-32-bytes"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="choose-a-strong-admin-password"
docker compose up --build
```

Flyway applies versioned migrations from `src/main/resources/db/migration`. Existing non-empty databases are baselined automatically; fresh databases are created entirely from migrations.

### 4. Explore the API
Swagger UI: **http://localhost:8080/swagger-ui.html**
OpenAPI spec: **http://localhost:8080/api-docs**

Import `postman_collection.json` (included in this repo) into Postman for ready-made requests against every endpoint.

## API Reference

All list endpoints support standard Spring pagination/sorting params: `?page=0&size=10&sort=id,asc`.
All responses are wrapped in `ApiResponse<T>`: `{ "success": true, "message": "...", "data": ... }`.

### Students — `/api/students`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Create a student |
| GET | `/` | List students (combinable filters: `branch`, `minCgpa`, `active`) |
| GET | `/{id}` | Get student by id |
| PUT | `/{id}` | Update student |
| PATCH | `/{id}/deactivate` | Deactivate student |
| DELETE | `/{id}` | Delete student |

### Companies — `/api/companies`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Register a company |
| GET | `/` | List companies (filter: `name`) |
| GET | `/{id}` | Get company by id |
| PUT | `/{id}` | Update company |
| PATCH | `/{id}/deactivate` | Deactivate company |
| DELETE | `/{id}` | Delete company |

### Jobs — `/api/jobs`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Create a job opening |
| GET | `/` | List jobs (filters: `activeOnly`, `companyId`) |
| GET | `/{id}` | Get job by id |
| PUT | `/{id}` | Update job |
| PATCH | `/{id}/deactivate` | Close a job |
| PATCH | `/{id}/activate` | Reopen a job |
| DELETE | `/{id}` | Delete job |

### Applications — `/api/applications`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Apply for a job (`studentId`, `jobId`) |
| GET | `/` | List applications (filters: `studentId`, `jobId`, `status`) |
| GET | `/{id}` | Get application by id |
| PUT | `/{id}` | Update application status |

### Interviews — `/api/interviews`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Schedule an interview round |
| GET | `/` | List interviews (filter: `applicationId`) |
| GET | `/{id}` | Get interview by id |
| PUT | `/{id}` | Update result + feedback |

### Placements — `/api/placements`
| Method | Path | Description |
|---|---|---|
| POST | `/` | Create a placement record (from a `SELECTED` application) |
| GET | `/` | List all placements |
| GET | `/{id}` | Get placement by id |

### Dashboard — `/api/dashboard`
| Method | Path | Description |
|---|---|---|
| GET | `/` | Aggregate stats: total students/companies, active jobs, applications, shortlisted, selected, placements |

## Sample Request Flow (matches the expected project flow)

1. `POST /api/companies` → register a company
2. `POST /api/jobs` → post a job under that company
3. `POST /api/students` → register a student
4. `POST /api/applications` → student applies (eligibility checked automatically)
5. `PUT /api/applications/{id}` → `{"status": "SHORTLISTED"}`
6. `POST /api/interviews` → schedule a round for that application
7. `PUT /api/interviews/{id}` → `{"result": "PASS", "feedback": "Strong DSA fundamentals"}`
8. `PUT /api/applications/{id}` → `{"status": "SELECTED"}`
9. `POST /api/placements` → `{"applicationId": ..., "joiningDate": "2027-07-01", "packageOffered": 8.5}`
10. `GET /api/dashboard` → see the updated stats

## Viva Prep Notes

- **Relationships**: Company 1–N Job, Student 1–N Application, Job 1–N Application, Application 1–N Interview, Student 1–1 Placement, Student N–N Skill.
- **Why DTOs instead of exposing entities**: avoids lazy-loading serialization issues, decouples the API contract from the DB schema, and lets each endpoint shape exactly the data it needs.
- **Why `@Transactional` on services, not controllers**: keeps the transaction boundary at the business-logic layer, so a single service method's DB operations either all succeed or all roll back together.
- **Global exception handling**: centralizes error formatting (`ErrorResponse`) so controllers stay free of try/catch blocks; each custom exception maps to a specific HTTP status.
