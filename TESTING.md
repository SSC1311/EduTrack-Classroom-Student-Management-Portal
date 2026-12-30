# EduTrack test guide

## Automated tests included

- `BatchEntryServiceTest`: create, list, lookup, update, missing-record handling, delete, and prevention of deleting a batch that still has students.
- `StudentServiceTest`: batch existence checks, create, list, lookup, batch filtering, update, and delete.
- `MongoDbIntegrationTest`: real HTTP requests through Spring Boot with actual MongoDB repositories. Covers create/read/list/update/delete flows for batches and students, persistence checks, invalid IDs, and HTTP 409 protection when deleting a batch with students.

## Verification performed while preparing this ZIP

The test source files and run scripts were added and reviewed. I attempted to start the Maven Wrapper test command in the build environment, but the wrapper could not download Maven 3.10.2 from Maven Central (`wget: Failed to fetch https://repo.maven.apache.org/...`). Docker and `mongod` are also not installed in that environment. Therefore no Maven test execution or live MongoDB integration result is claimed for this build environment.

## Run unit tests without Docker

- Windows PowerShell from the project root: `./run-unit-tests-windows.ps1`
- macOS/Linux from the project root: `./run-unit-tests-linux.sh`

## Run on a machine with Docker and internet access

- Windows: `.
un-integration-tests-windows.ps1`
- macOS/Linux: `./run-integration-tests-linux.sh`

The scripts start the MongoDB 8.0 container on host port `27018` (leaving an existing local MongoDB on `27017` untouched), use the dedicated `edutrack_test` database, enable the integration test, and run the entire Maven test suite. Keep the test URI pointed only at this disposable test database.
