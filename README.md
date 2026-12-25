# JobMonitor REST API

A Spring Boot service that validates pipe-delimited customer CSV files, writes pass/fail reports, and records each run (a **job**) and each row (an **entry**) in a relational database.

## How it works

1. You send `POST /api/jobs` with an input directory and an output directory.
2. The engine reads the `.csv` files directly inside the input directory (subfolders are ignored).
3. Each file and row is validated.
4. Reports are written to the output directory.
5. The job and its entries are saved to the database.

The request is processed synchronously: the response arrives when the job has finished.

## Requirements

- **JDK 24 or later** (25 LTS recommended). `JobService` imports from `java.lang.classfile`, which older versions can't compile without preview features. The import is unused, so removing it lowers this requirement to JDK 21.
- **Spring Boot 4**, built with Maven or Gradle
- A relational database supported by Hibernate, with its JDBC driver

Dependencies the code expects:

| Purpose | Artifact |
|---|---|
| Web API | `spring-boot-starter-webmvc` |
| Persistence | `spring-boot-starter-data-jpa` |
| Database | your JDBC driver |
| Testing | `spring-boot-starter-webmvc-test` |

## Setup

### 1. Create two databases

Create one for the application and a separate one for tests.

> **Warning:** the tests drop and recreate tables and delete all rows. Never point `DB_TEST_URL` at a database you care about.

### 2. Create a `.env` file

Put it in the directory you run the application from (normally the project root), and add it to `.gitignore`.

```properties
DB_URL=jdbc:postgresql://localhost:5432/jobmonitor
DB_TEST_URL=jdbc:postgresql://localhost:5432/jobmonitor_test
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

The URLs above are PostgreSQL examples. For another database, use its JDBC URL format.

The application creates and updates its tables automatically (`ddl-auto=update`).

#### Security settings

Add these to `.env`. Both are **off when unset**, so set them before anyone else can reach the server.

```properties
API_KEY=a-long-random-value
ALLOWED_BASE_DIR=/srv/jobmonitor/data
```

Generate a key with `openssl rand -hex 32`, or in Windows PowerShell:

```powershell
$b = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
-join ($b | ForEach-Object { $_.ToString("x2") })
```

Restart the application after editing `.env`. To confirm the key check is on, send a request without the header and expect `401`.

- `API_KEY`: every request must send it in an `API-KEY` header, or it gets `401`.
- `ALLOWED_BASE_DIR`: input and output directories must be inside this folder. The folder must exist.

This is one shared key, not user accounts. Use HTTPS if requests leave your machine. The folder check applies to the directories you name, not to links inside them.

### 3. Run

```bash
# Maven
./mvnw spring-boot:run

# Gradle
./gradlew bootRun
```

The API starts on `http://localhost:8080`.

### 4. Create your first job

```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Content-Type: application/json" \
  -H "API-KEY: $API_KEY" \
  -d '{"inputDirectory": "/path/to/input", "outputDirectory": "/path/to/output"}'
```

Omit the `API-KEY` header if you haven't set a key; otherwise make sure `API_KEY` is also set in your shell. Both directories must already exist on the machine running the server. On Windows, use forward slashes (`C:/data/input`) or doubled backslashes.

Example response (`201 Created`):

```json
{
  "jobId": 1,
  "status": "COMPLETED",
  "timeStarted": "2026-12-24T21:00:00.123456",
  "timeCompleted": "2026-12-24T21:00:00.456789",
  "totalEntries": 12,
  "validEntries": 1,
  "invalidEntries": 11,
  "rejectedEntries": 0
}
```

## Input format

Files are UTF-8, separated by `|`, and must start with exactly this header:

```
customerId|firstName|lastName|email|accountBalance
4304|Dylan|Troche|dylan@example.com|405
```

A whole file is **rejected** if it is blank, has a different header, or has no rows after the header. A byte-order mark (BOM) before the header also causes rejection.

A row is **invalid** if any of these apply:

| Field | Rule |
|---|---|
| Row | Must have exactly 5 columns |
| `customerId` | Must be an integer |
| `firstName`, `lastName` | Latin letters, optionally joined by `-`, `'` or `.`. Spaces are not allowed |
| `email` | Must be a standard `name@domain.tld` address |
| `accountBalance` | Must be a number. Rounded to 2 decimal places |
| Duplicates | A `customerId` already used earlier in the same job is invalid |

Files are processed in alphabetical order, ignoring case.

## Output

| Folder in output directory | Contents |
|---|---|
| `passed/` | Valid rows |
| `failed/` | Invalid rows, with all failure reasons in one column |
| `invalid/` | Rejected files with reasons (only written if any were rejected) |
| `summary/` | Text summary of the run |

Report filenames include a timestamp and a random suffix, so runs don't overwrite each other. CSV values containing commas, quotes or line breaks are quoted.

## Job fields and statuses

| Field | Meaning |
|---|---|
| `totalEntries` | Rows read from accepted files |
| `validEntries` / `invalidEntries` | Rows that passed or failed validation |
| `rejectedEntries` | Number of rejected **files**, not rows |

| Status | Meaning |
|---|---|
| `PENDING` | Job created and not yet finished |
| `COMPLETED` | Entries were saved. Some rows or files may still be invalid |
| `COMPLETED_WITH_ERRORS` | Saving entries failed. None of the job's entries are saved |

## API reference

### Jobs

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/jobs` | Create and run a job |
| `GET` | `/api/jobs` | List jobs |
| `GET` | `/api/jobs/{id}` | Get one job |
| `GET` | `/api/jobs/{id}/stats` | Statistics for a job |
| `GET` | `/api/jobs/{jobId}/entries` | Entries for a job |
| `GET` | `/api/jobs/{jobId}/entries/valid` | Valid entries for a job |
| `GET` | `/api/jobs/{jobId}/entries/invalid` | Invalid entries for a job |
| `GET` | `/api/jobs/{jobId}/entries/stats` | Same response as `/api/jobs/{id}/stats` |

A stats response looks like this:

```json
{
  "jobId": 1,
  "status": "COMPLETED",
  "filesProcessed": 1,
  "rejectedFiles": 0,
  "totalEntries": 12,
  "validEntries": 1,
  "invalidEntries": 11,
  "validPercentage": 8.33,
  "durationMillis": 333
}
```

### Entries

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/entries` | List all entries |
| `GET` | `/api/entries/{id}` | Get one entry |
| `GET` | `/api/entries/valid` | All valid entries |
| `GET` | `/api/entries/invalid` | All invalid entries |
| `GET` | `/api/entries/customer/{customerId}` | Entries for a customer |

List endpoints are paginated with `page` (starting at 0), `size` (default 20) and `sort`:

```
GET /api/entries?page=0&size=50&sort=entryId,desc
```

An entry looks like this:

```json
{
  "entryId": 1,
  "customerId": 4304,
  "jobId": 1,
  "processedAt": "2026-12-24T21:00:00.234567",
  "sourceFile": "/path/to/input/customers.csv",
  "validity": true,
  "rejectedReason": "[]"
}
```

A non-numeric `customerId` is stored as `0`.

### Errors

A bad or disallowed directory returns `400`, a missing or wrong API key returns `401`, and an unknown path, job ID or entry ID returns `404`. Errors raised by the job and entry endpoints look like this:

```json
{
  "timestamp": "2026-12-24T21:00:00.000000",
  "status": 404,
  "error": "404 NOT_FOUND",
  "message": "Job not found: 999",
  "path": "/api/jobs/999"
}
```

## Tests

```bash
./mvnw test     # Maven
./gradlew test  # Gradle
```

Tests use the `test` profile and `DB_TEST_URL`. Run them from the project root, because they read `src/test/resources/test1.csv` by relative path.

Tests don't use your `API_KEY`. `application-test.properties` leaves both security settings blank, and `SecurityTests` turns them on for itself with the key `test-key`:

```properties
jobmonitor.api-key=
jobmonitor.allowed-base-dir=
```

If requests in tests return `401` unexpectedly, check that these lines are still blank and that `ApiKeyFilter` and `SecurityTests` use the same header name, `API-KEY`.

## Command-line mode

The validation engine also runs without Spring or a database. Run `engine.Main`, choose a folder in the dialog, and reports are written to `./output`. It needs a desktop environment.

```bash
javac -d out src/main/java/engine/*.java
java -cp out engine.Main
```

## Project structure

```
src/main/java/
├── engine/                 CSV discovery, validation and report writing
└── com/jobmonitor/jobmonitor/
    ├── controllers/        REST endpoints and error handling
    ├── services/           Job and entry logic
    ├── repositories/       Data access, including batch insert
    ├── records/            Database entities
    └── dtos/               Request and response objects
```
