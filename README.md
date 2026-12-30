# EduTrack – Classroom & Student Management Portal

EduTrack is a Java/Spring Boot REST backend with MongoDB persistence and a Java menu-driven HTTP client.

## Requirements

- JDK 17 or later
- Docker Desktop with Docker Compose (for the reproducible MongoDB integration test)
- Internet access the first time Maven Wrapper runs, so it can download Maven and dependencies

## Run the application

1. Start MongoDB locally, or use the included Docker Compose service:

   ```bash
   docker compose up -d mongodb
   ```

2. Start the backend:

   Windows:
   ```powershell
   cd MarvellousFullStackPortal
   .\mvnw.cmd spring-boot:run
   ```

   macOS/Linux:
   ```bash
   cd MarvellousFullStackPortal
   ./mvnw spring-boot:run
   ```

3. Start the Java client in another terminal:

   Windows: run `run-client-windows.bat` from this folder.
   macOS/Linux: run `./run-client-linux.sh`.

The backend defaults to `mongodb://localhost:27017/edutrack` for your existing local MongoDB. The Docker Compose integration-test database is isolated on host port `27018` and uses `mongodb://localhost:27018/edutrack_test`.

## Automated backend tests

Unit tests use JUnit 5 and Mockito and do not require MongoDB. From the project root, run `run-unit-tests-windows.ps1` in PowerShell or `./run-unit-tests-linux.sh` on macOS/Linux. Alternatively, run the commands below from the backend folder:

```bash
cd MarvellousFullStackPortal
./mvnw test
```

On Windows use `mvnw.cmd test`.

## Real MongoDB integration test

The end-to-end integration test sends HTTP requests to a running Spring Boot server and verifies that batch and student documents are actually persisted, queried, and deleted in MongoDB. It also checks that deleting a batch with assigned students returns HTTP 409.

The integration test is disabled during ordinary unit-test runs. To run it against a dedicated local test database:

Windows PowerShell:
```powershell
.\run-integration-tests-windows.ps1
```

macOS/Linux:
```bash
./run-integration-tests-linux.sh
```

These scripts start MongoDB using `docker compose`, set `MONGODB_URI` to `edutrack_test`, enable the integration test, and execute the Maven test suite. The integration test clears the collections in that dedicated test database before running. **Never point `MONGODB_URI` at production or personal data.**

To stop MongoDB:
```bash
docker compose down
```

To also delete the local test database volume (destructive):
```bash
docker compose down -v
```

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Backend health |
| POST | `/api/batches` | Create batch |
| GET | `/api/batches` | List batches |
| GET | `/api/batches/{id}` | Get batch |
| PUT | `/api/batches/{id}` | Update batch |
| DELETE | `/api/batches/{id}` | Delete empty batch |
| POST | `/api/students` | Create student |
| GET | `/api/students` | List students |
| GET | `/api/students/{id}` | Get student |
| GET | `/api/students/batch/{batchId}` | List students in batch |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Delete student |

Batch deletion is rejected with HTTP 409 while students are assigned to the batch. Delete or reassign those students first.

## Test scope and honest verification note

`BatchEntryServiceTest` and `StudentServiceTest` cover service behavior with mocked repositories. `MongoDbIntegrationTest` exercises the real HTTP + Spring Data MongoDB path when explicitly enabled.

The integration test requires Docker and a local MongoDB container. Docker publishes that container on `127.0.0.1:27018`, so it does not conflict with a MongoDB server already using port `27017`. The project ZIP cannot access a MongoDB instance running on another person's computer. Run the included integration script on the target machine to verify that machine's Docker/MongoDB environment.
