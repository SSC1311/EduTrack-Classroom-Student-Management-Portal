# EduTrack project audit and verification status

## Reviewed implementation

- Spring Boot REST API for batches and students.
- MongoDB repositories and persistence entities.
- Service-layer rules, including requiring an existing batch for student assignment and preventing deletion of a batch with assigned students.
- Bean validation and centralized API exception responses.
- JUnit 5 / Mockito service tests.
- Opt-in HTTP + real MongoDB integration tests.
- Java HTTP console client.

## Corrections included in this revision

1. Docker Compose publishes its MongoDB container on `127.0.0.1:27018`, leaving an existing local MongoDB server on port `27017` untouched.
2. Windows and Linux integration scripts use the isolated `edutrack_test` database on port `27018`.
3. The Windows integration script now checks the Docker Compose exit code before proceeding to Maven.
4. The integration test exercises batch and student create, read, list, update and delete flows, checks MongoDB persistence, invalid IDs, and the HTTP 409 rule for deleting a batch that still has students.
5. Student `batchId` is validated as non-blank.
6. The Maven compiler target and documentation use Java 17 or later, matching the JDK 17 desktop setup previously reported by the project owner.
7. Added dedicated unit-test runner scripts that do not require Docker.

## Verification limitations

The source and configuration files were inspected. A Maven test run was attempted in the preparation environment, but the Maven Wrapper could not download Maven 3.10.2 from Maven Central (`wget: Failed to fetch ...`). The preparation environment also does not provide a running Docker Engine or MongoDB service. Consequently, no successful Maven test run or live MongoDB integration run is claimed here.

Run `run-unit-tests-windows.ps1` first on the user's machine. Once Docker is healthy, run `run-integration-tests-windows.ps1`. Review Maven's `target/surefire-reports` output before describing the tests as passed.

## Known project scope

This is a portfolio / learning backend, not a production-secured deployment. Authentication, authorization, pagination, audit logging, rate limiting, and production secret management are outside the current implementation scope.
