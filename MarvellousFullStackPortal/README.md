# EduTrack – Classroom & Student Management Portal

A Java 17 or later / Spring Boot REST backend with MongoDB persistence and a menu-driven Java client.

## Project modules

- `MarvellousFullStackPortal/` – Spring Boot backend (REST APIs, validation, services, MongoDB repositories).
- `EduTrack-Client/` – Java 17 or later console client using the built-in `HttpClient` (no third-party client dependency).

## Prerequisites

- JDK 17 or later
- MongoDB Community Server running locally, or a MongoDB connection string
- Maven 3.9+ (or use the included Maven Wrapper)

## Configure and run the backend

The default MongoDB URI is `mongodb://localhost:27017/edutrack`. The Docker Compose integration-test MongoDB is published on host port `27018` and uses the separate `edutrack_test` database.

Windows CMD:

```bat
set MONGODB_URI=mongodb://localhost:27017/edutrack
mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
export MONGODB_URI=mongodb://localhost:27017/edutrack
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080`. Health check: `GET /api/health`.

## REST API

### Batches

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/batches` | Create batch |
| GET | `/api/batches` | List batches (returns `[]` when empty) |
| GET | `/api/batches/{id}` | Get one batch |
| PUT | `/api/batches/{id}` | Replace/update batch fields |
| DELETE | `/api/batches/{id}` | Delete batch (blocked with HTTP 409 while students are assigned) |

Batch JSON:

```json
{
  "name": "Java Full Stack",
  "fees": 5000,
  "schedule": "Monday to Friday, 10:00 AM",
  "duration": "3 months",
  "trainer": "Piyush Khairnar"
}
```

### Students

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/students` | Add student to an existing batch |
| GET | `/api/students` | List all students |
| GET | `/api/students/{id}` | Get one student |
| GET | `/api/students/batch/{batchId}` | List students in a batch |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Delete student |

Student JSON (use a real batch ID returned by the batch create API):

```json
{
  "name": "Amit Patil",
  "contact": "9876543210",
  "email": "amit@example.com",
  "enrollmentDate": "2026-12-30",
  "batchId": "507f1f77bcf86cd799439011"
}
```

Validation checks required names, schedule, duration, trainer, student contact, enrollment date, non-negative fees, valid email when supplied, and valid/existing batch assignment. MongoDB IDs must be 24-character hexadecimal ObjectId strings.

## Run the Java client

In a second terminal after starting the backend:

```bash
cd EduTrack-Client
javac -d out src/main/java/com/marvellous/edutrack/client/Main.java
java -cp out com.marvellous.edutrack.client.Main
```

Optional custom API base URL:

```bash
java -cp out com.marvellous.edutrack.client.Main http://localhost:8080/api
```

## Run tests

From the backend folder:

```bash
./mvnw test
```

Windows CMD: `mvnw.cmd test`.

The automated unit tests cover batch update fields, prevention of deleting a batch with assigned students, missing batch behavior, and student-to-existing-batch validation. A live MongoDB integration test should also be run in the target environment.

## Notes

- Batch and student records are stored in separate MongoDB collections. A student stores the batch's MongoDB ID in `batchId`.
- Deleting a batch that still has students is deliberately rejected to prevent orphaned student records.
- This is a local learning/demo application. Authentication, authorization, audit history, pagination, and production deployment hardening are not included.
