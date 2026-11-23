# DataGuard

A REST API for **data cataloging and data quality assessment**, built with Java and Spring Boot.

DataGuard lets an organization register its data assets, classify them according to the
**NDMO Data Classification** levels (Top Secret, Secret, Restricted, Public), flag datasets that
contain personal data (PDPL), and run automated quality assessments on CSV files.

## Features

- **Data catalog**: register, search, update and delete datasets with metadata (owner, source system, classification, personal-data flag).
- **Automated data quality assessment**: upload a CSV and get a report scored on three dimensions:
  - **Completeness**: share of non-empty cells
  - **Uniqueness**: share of rows that are not duplicates
  - **Validity**: share of values matching the column's detected type (number, ISO date, email)
  - Per-column breakdown, plus an assessment history per dataset to track quality over time.
- **Role-based access control** with Spring Security:

  | Role | Permissions |
  |------|-------------|
  | `VIEWER` | Read the catalog and quality reports |
  | `STEWARD` | Viewer permissions + register/update datasets and run assessments |
  | `ADMIN` | Everything + delete datasets and read the audit log |

- **Audit log**: every create, update, delete and assessment is recorded with user and timestamp, including classification changes.
- **Consistent error handling** using RFC 7807 Problem Details.
- **Interactive API documentation** with Swagger UI.

## Tech stack

Java 17 · Spring Boot 3 · Spring Data JPA · Spring Security · PostgreSQL · Swagger/OpenAPI · JUnit 5 · Docker · GitHub Actions

## Architecture

```
controller/   REST endpoints (HTTP layer)
service/      Business logic, including the CSV quality analyzer
repository/   Spring Data JPA repositories
model/        JPA entities (Dataset, QualityReport, AuditLog)
dto/          Request/response records with validation
config/       Security and OpenAPI configuration
exception/    Custom exceptions and global error handler
```

The quality analyzer (`CsvQualityAnalyzer`) has no framework dependencies, so its logic is unit tested in isolation.

## Getting started

### Option 1: Docker (recommended)

```bash
docker compose up --build
```

### Option 2: Run locally

Requires Java 17+, Maven and a running PostgreSQL database named `dataguard`.

```bash
mvn spring-boot:run
```

The API runs at `http://localhost:8080`, and Swagger UI at `http://localhost:8080/swagger-ui.html`.

### Demo users

| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin123` | ADMIN |
| `steward` | `steward123` | STEWARD |
| `viewer` | `viewer123` | VIEWER |

Passwords can be overridden with the `ADMIN_PASSWORD`, `STEWARD_PASSWORD` and `VIEWER_PASSWORD` environment variables.

## Example usage

Register a dataset:

```bash
curl -u steward:steward123 -X POST http://localhost:8080/api/datasets \
  -H "Content-Type: application/json" \
  -d '{
        "name": "Employee Master Data",
        "description": "Core HR records",
        "owner": "HR Department",
        "sourceSystem": "HRMS",
        "classification": "RESTRICTED",
        "containsPersonalData": true
      }'
```

Run a quality assessment with the included sample file:

```bash
curl -u steward:steward123 -X POST http://localhost:8080/api/datasets/1/quality-reports \
  -F "file=@sample-data/employees.csv"
```

The sample file contains a missing email, an invalid email, a non-ISO date and a duplicate row, so the report shows
completeness 93.75%, uniqueness 87.5%, validity 95.56% and an overall score of 92.27%.

## API endpoints

| Method | Endpoint | Role |
|--------|----------|------|
| GET | `/api/datasets?classification=&search=` | Viewer+ |
| GET | `/api/datasets/{id}` | Viewer+ |
| POST | `/api/datasets` | Steward+ |
| PUT | `/api/datasets/{id}` | Steward+ |
| DELETE | `/api/datasets/{id}` | Admin |
| POST | `/api/datasets/{id}/quality-reports` | Steward+ |
| GET | `/api/datasets/{id}/quality-reports` | Viewer+ |
| GET | `/api/quality-reports/{reportId}` | Viewer+ |
| GET | `/api/audit-logs` | Admin |

## Running tests

```bash
mvn test
```

## Roadmap

- JWT authentication and a database-backed user store
- Power BI dashboard connected to quality report history
- Additional quality dimensions (timeliness, consistency across datasets)
- Excel (.xlsx) file support
