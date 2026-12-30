# EduTrack Architecture

## System overview

EduTrack is organized into three runtime components: a Java console client, a Spring Boot REST API, and MongoDB persistence.

```mermaid
flowchart LR
    U[User] --> C[Java menu-driven client]
    C -->|HTTP / JSON| API[Spring Boot REST API]
    API --> SC[REST Controllers]
    SC --> SV[Service Layer]
    SV --> RP[Spring Data MongoDB Repositories]
    RP --> DB[(MongoDB)]
    SC --> EH[Centralized API Exception Handler]
    EH -->|JSON error response| C
```

## Component responsibilities

| Component | Responsibility |
|---|---|
| Java client | Presents the command-line menu, collects batch/student input, sends HTTP requests, and prints API responses. |
| REST controllers | Expose health, batch, and student endpoints under `/api`. |
| Service layer | Applies business rules, such as requiring an existing batch for student enrollment and preventing deletion of a batch that still has students. |
| Repositories | Use Spring Data MongoDB to read and write documents. |
| MongoDB | Stores batch and student documents in the `BatchDetails` and `StudentDetails` collections. |
| API exception handler | Converts validation, invalid-ID, missing-resource, and conflict errors into structured JSON responses. |

## Request lifecycle

1. The user selects an operation in the Java client.
2. The client creates an HTTP request with a JSON body when required.
3. A Spring REST controller validates and routes the request.
4. The service layer applies the relevant business rules.
5. A Spring Data repository performs the MongoDB operation.
6. The controller returns the resource or an appropriate HTTP status.
7. The client prints the HTTP status and response body.

## Data model

### Batch

A batch document contains:

- `id`: MongoDB document identifier.
- `name`: batch name.
- `fees`: non-negative integer fee.
- `schedule`: schedule description.
- `duration`: duration description.
- `trainer`: trainer name.

### Student

A student document contains:

- `id`: MongoDB document identifier.
- `name`: student name.
- `contact`: contact number (7–20 permitted characters).
- `email`: optional email address, validated when supplied.
- `enrollmentDate`: date in ISO format (`YYYY-MM-DD`).
- `batchId`: identifier of an existing batch.

The student-to-batch association is stored as `batchId`; it is not documented as a MongoDB-enforced foreign key.

## Configuration

The backend reads these environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `MONGODB_URI` | `mongodb://localhost:27017/edutrack` | MongoDB connection string |
| `SERVER_PORT` | `8080` | HTTP server port |

Docker Compose is provided as an optional way to run an isolated MongoDB instance for the integration-test workflow. A locally installed MongoDB server can be used for normal development.
