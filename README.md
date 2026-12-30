# EduTrack — Classroom & Student Management Portal

A Java-based classroom and student management system built with **Java 17, Spring Boot, REST APIs and MongoDB**. EduTrack provides batch management and student enrollment through a Spring Boot backend and a menu-driven Java HTTP client.

[![Java](https://img.shields.io/badge/Java-17+-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)](https://spring.io/projects/spring-boot)
[![MongoDB](https://img.shields.io/badge/Database-MongoDB-green)](https://www.mongodb.com/)
[![API](https://img.shields.io/badge/API-REST-blue)](https://www.ibm.com/think/topics/rest-apis)
[![Build](https://img.shields.io/badge/Build-Maven-blue)](https://maven.apache.org/)

## Overview

EduTrack helps manage classroom batches and their student enrollments. The application is split into:

- **Backend:** Spring Boot REST API with validation, service-layer business rules and MongoDB persistence.
- **Client:** A menu-driven Java console application that communicates with the backend over HTTP using the JDK `HttpClient`.

This repository contains the complete source for both components.

## Key features

### Batch management
- Create, view, update and delete classroom batches.
- Store batch name, fees, schedule, duration and trainer.
- Prevent deletion of a batch while students are assigned to it.

### Student management
- Enroll students into an existing batch.
- View all students or filter students by batch.
- Retrieve, update and delete student records.
- Validate required fields, email format, contact-number format and enrollment date.

### Backend and API
- RESTful endpoints for health checks, batches and students.
- MongoDB document persistence through Spring Data MongoDB.
- Centralized JSON error responses for invalid input, missing resources and business-rule conflicts.
- Unit tests using JUnit 5 and Mockito, plus an opt-in real MongoDB HTTP integration test.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Backend framework | Spring Boot |
| API | Spring MVC / REST, JSON |
| Database | MongoDB |
| Data access | Spring Data MongoDB |
| Validation | Jakarta Bean Validation |
| HTTP client | Java `java.net.http.HttpClient` |
| Build | Maven Wrapper |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Optional integration-test database | MongoDB through Docker Compose |

## Architecture

```mermaid
flowchart LR
    U[User] --> CLI[Java menu-driven client]
    CLI -->|HTTP / JSON| API[Spring Boot REST API]
    API --> CTRL[REST Controllers]
    CTRL --> SVC[Service Layer]
    SVC --> REPO[Spring Data MongoDB]
    REPO --> DB[(MongoDB)]
    CTRL --> ERR[Centralized Exception Handler]
    ERR -->|JSON error response| CLI
```

**Request flow:** User action → Java client → HTTP request → REST controller → service/business rules → MongoDB repository → JSON/HTTP response.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for component responsibilities, data model and configuration details.

## Repository structure

```text
.
├── EduTrack-Client/
│   ├── src/main/java/...
│   └── README.md
├── MarvellousFullStackPortal/
│   ├── src/main/java/...
│   ├── src/main/resources/application.properties
│   ├── src/test/java/...
│   ├── pom.xml
│   └── mvnw / mvnw.cmd
├── docs/
│   ├── ARCHITECTURE.md
│   ├── API_REFERENCE.md
│   └── screenshots/
├── docker-compose.yml
├── run-backend-windows.bat
├── run-client-windows.bat
├── run-unit-tests-windows.ps1
├── run-integration-tests-windows.ps1
├── PROJECT_AUDIT.md
└── TESTING.md
```

## Getting started

### Prerequisites

- JDK 17 or later.
- MongoDB running locally, or an available MongoDB connection string.
- Internet access for the first Maven Wrapper run to download Maven and dependencies.

Docker is **not required** for the normal local run if MongoDB is already installed and running. Docker Compose is included as an optional route for the isolated MongoDB integration-test workflow.

### 1. Start MongoDB

By default, the backend connects to:

```text
mongodb://localhost:27017/edutrack
```

Start your local MongoDB service before launching the backend. Alternatively, the repository includes a Docker Compose MongoDB service; see the testing documentation if you choose that route.

### 2. Start the Spring Boot backend

From the repository root:

**Windows PowerShell**

```powershell
cd .\MarvellousFullStackPortal
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
cd MarvellousFullStackPortal
./mvnw spring-boot:run
```

The API listens on port `8080` by default.

Optional environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `MONGODB_URI` | `mongodb://localhost:27017/edutrack` | MongoDB connection string |
| `SERVER_PORT` | `8080` | Backend HTTP port |

### 3. Check the API

Once the backend is running, open or call:

```text
GET http://localhost:8080/api/health
```

Expected response:

```text
EduTrack API is running
```

### 4. Run the Java client

Open a **second terminal** at the repository root.

**Windows:** run:

```powershell
.\run-client-windows.bat
```

**macOS / Linux:**

```bash
./run-client-linux.sh
```

The client displays a menu for batch and student operations. It connects to `http://localhost:8080/api` by default.

The client can also be launched with a custom API base URL; see [EduTrack-Client/README.md](EduTrack-Client/README.md).

## REST API

Base URL: `http://localhost:8080/api`

### Health

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Check whether the API is running. |

### Batches

| Method | Endpoint | Description |
|---|---|---|
| POST | `/batches` | Create a batch. |
| GET | `/batches` | List all batches. |
| GET | `/batches/{id}` | Retrieve a batch. |
| PUT | `/batches/{id}` | Update a batch. |
| DELETE | `/batches/{id}` | Delete a batch when it has no assigned students. |

### Students

| Method | Endpoint | Description |
|---|---|---|
| POST | `/students` | Enroll a student in an existing batch. |
| GET | `/students` | List all students. |
| GET | `/students/{id}` | Retrieve a student. |
| GET | `/students/batch/{batchId}` | List students in a batch. |
| PUT | `/students/{id}` | Update a student. |
| DELETE | `/students/{id}` | Delete a student. |

For request-body examples, validation rules, response codes and sample cURL commands, see the [REST API reference](docs/API_REFERENCE.md).

## Testing

### Unit tests

Unit tests use JUnit 5 and Mockito and do not require Docker or a running MongoDB instance.

**Windows PowerShell (from repository root):**

```powershell
.\run-unit-tests-windows.ps1
```

**macOS / Linux (from repository root):**

```bash
./run-unit-tests-linux.sh
```

Alternatively, run Maven directly from the backend folder:

```bash
./mvnw test
```

On Windows, use `mvnw.cmd test`.

### MongoDB integration test

The opt-in integration test exercises HTTP requests against a running Spring Boot application and a dedicated MongoDB test database. The provided integration scripts use Docker Compose and publish the test MongoDB instance on host port `27018`, separate from the default local MongoDB port `27017`.

- Windows: `.`\`run-integration-tests-windows.ps1`
- macOS / Linux: `./run-integration-tests-linux.sh`

**Caution:** The integration test clears collections in its dedicated test database. Never set `MONGODB_URI` to production or personal data. Docker integration testing is optional; the normal application can use a locally running MongoDB service.

See [TESTING.md](TESTING.md) for the test scope and [PROJECT_AUDIT.md](PROJECT_AUDIT.md) for the current verification notes. Do not assume tests passed unless you have run them and checked the test reports on your machine.

## Screenshots

Genuine application screenshots are not yet included. The [screenshot guide](docs/screenshots/README.md) lists the recommended captures and filenames. Add screenshots of the running client using sample data only; do not publish real student contact details or other personal information.

## Current scope and limitations

EduTrack is a portfolio / learning project. The current implementation does not include authentication or authorization, pagination, rate limiting, production audit logging, or production secret management. It should not be presented as a production-secured deployment.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [REST API reference](docs/API_REFERENCE.md)
- [Java client guide](EduTrack-Client/README.md)
- [Testing guide](TESTING.md)
- [Project audit and verification notes](PROJECT_AUDIT.md)
- [Screenshot capture guide](docs/screenshots/README.md)

## License

No license has been added yet. Contact the repository owner before reusing or redistributing this project.
