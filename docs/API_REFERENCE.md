# EduTrack REST API Reference

Base URL (default): `http://localhost:8080/api`

All request bodies are JSON. Dates use ISO-8601 format: `YYYY-MM-DD`.

## Health

| Method | Endpoint | Success | Description |
|---|---|---:|---|
| GET | `/health` | 200 | Returns `EduTrack API is running`. |

## Batch endpoints

| Method | Endpoint | Success | Description |
|---|---|---:|---|
| POST | `/batches` | 201 | Create a batch. |
| GET | `/batches` | 200 | List all batches. |
| GET | `/batches/{id}` | 200 | Fetch one batch by MongoDB ID. |
| PUT | `/batches/{id}` | 200 | Update a batch. |
| DELETE | `/batches/{id}` | 204 | Delete a batch if no students are assigned. |

### Batch request example

```json
{
  "name": "Java Full Stack",
  "fees": 15000,
  "schedule": "Mon-Wed-Fri, 10:00 AM",
  "duration": "3 months",
  "trainer": "Trainer Name"
}
```

The `fees` value must be zero or greater. The other listed fields must not be blank.

## Student endpoints

| Method | Endpoint | Success | Description |
|---|---|---:|---|
| POST | `/students` | 201 | Enroll a student in an existing batch. |
| GET | `/students` | 200 | List all students. |
| GET | `/students/{id}` | 200 | Fetch one student by MongoDB ID. |
| GET | `/students/batch/{batchId}` | 200 | List students assigned to a batch. |
| PUT | `/students/{id}` | 200 | Update student details and batch assignment. |
| DELETE | `/students/{id}` | 204 | Delete a student. |

### Student request example

```json
{
  "name": "Aarav Patil",
  "contact": "+91 9876543210",
  "email": "aarav@example.com",
  "enrollmentDate": "2026-12-30",
  "batchId": "REPLACE_WITH_EXISTING_24_CHARACTER_MONGODB_ID"
}
```

The `name`, `contact`, `enrollmentDate`, and `batchId` fields are required. The email field may be omitted or set to null. Contact accepts 7–20 characters from digits, plus, parentheses, spaces, and hyphens. The referenced batch must exist.

## Error responses

The centralized exception handler returns a JSON object with this shape:

```json
{
  "timestamp": "2026-12-30T10:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Cannot delete a batch while students are assigned to it. Move or delete its students first."
}
```

| HTTP status | Meaning | Typical cause |
|---:|---|---|
| 400 | Bad Request | Invalid MongoDB ID, invalid JSON/date, or failed bean validation. |
| 404 | Not Found | Batch or student does not exist, or a student references a missing batch. |
| 409 | Conflict | Attempt to delete a batch that still has assigned students. |

## Example calls

Check backend health:

```bash
curl http://localhost:8080/api/health
```

List batches:

```bash
curl http://localhost:8080/api/batches
```

Create a batch:

```bash
curl -X POST http://localhost:8080/api/batches \
  -H "Content-Type: application/json" \
  -d '{"name":"Java Full Stack","fees":15000,"schedule":"Mon-Wed-Fri","duration":"3 months","trainer":"Trainer Name"}'
```

List students in a batch:

```bash
curl http://localhost:8080/api/students/batch/REPLACE_WITH_BATCH_ID
```

## Notes

- Replace example IDs with real MongoDB ObjectId values returned by the API.
- The API currently does not implement authentication or authorization.
- Pagination, rate limiting, and production-grade audit logging are outside the current project scope.
