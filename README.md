# DataGuard

DataGuard is a REST API built with Java and Spring Boot for managing a data catalog and measuring data quality.

It is used to register datasets, classify them according to the NDMO data classification levels, mark datasets that contain personal data under PDPL, and run quality checks on CSV files.

## Features

- Data catalog: create, search, update and delete datasets with their owner, source system, classification level and personal data flag.
- Data quality checks: upload a CSV file for a dataset and receive a report with three scores:
  - Completeness: percentage of non-empty cells.
  - Uniqueness: percentage of rows that are not duplicates.
  - Validity: percentage of values that match the column type (number, ISO date or email).
- Each report includes a per-column breakdown, and all reports are stored to track quality over time.
- Role-based access control with Spring Security.
- Audit log for every create, update, delete and quality check, including classification changes.
- Error responses in RFC 7807 (Problem Details) format.
- API documentation with Swagger UI.

## Roles

| Role | Permissions |
|------|-------------|
| `VIEWER` | View the catalog and quality reports |
| `STEWARD` | Viewer permissions, plus register and update datasets and run quality checks |
| `ADMIN` | All permissions, including deleting datasets and viewing the audit log |

## Tech stack

Java 17, Spring Boot 3, Spring Data JPA, Spring Security, PostgreSQL, Swagger/OpenAPI, JUnit 5, Docker, GitHub Actions.

## Project structure

```
controller/   REST endpoints
service/      Business logic and the CSV quality analyzer
repository/   Spring Data JPA repositories
model/        JPA entities (Dataset, QualityReport, AuditLog)
dto/          Request and response records with validation
config/       Security and OpenAPI configuration
exception/    Custom exceptions and global error handler
```

The quality analyzer (`CsvQualityAnalyzer`) does not depend on Spring, so its logic is unit tested separately.

## Running the project

Using Docker:

```bash
docker compose up --build
```

Running locally requires Java 17, Maven and a PostgreSQL database named `dataguard`:

```bash
mvn spring-boot:run
```

The API runs on `http://localhost:8080` and Swagger UI on `http://localhost:8080/swagger-ui.html`.

### Demo users

| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin123` | ADMIN |
| `steward` | `steward123` | STEWARD |
| `viewer` | `viewer123` | VIEWER |

Passwords can be changed with the `ADMIN_PASSWORD`, `STEWARD_PASSWORD` and `VIEWER_PASSWORD` environment variables.

## Example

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

Run a quality check using the sample file:

```bash
curl -u steward:steward123 -X POST http://localhost:8080/api/datasets/1/quality-reports \
  -F "file=@sample-data/employees.csv"
```

The sample file contains a missing email, an invalid email, a date in the wrong format and a duplicate row. Expected result: completeness 93.75%, uniqueness 87.5%, validity 95.56%, overall score 92.27%.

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

## Tests

```bash
mvn test
```

## Planned improvements

- JWT authentication and storing users in the database
- Support for Excel (.xlsx) files
- Additional quality checks such as timeliness and cross-dataset consistency
- Power BI dashboard based on report history
