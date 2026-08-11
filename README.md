# Teachers Management API

Spring Boot backend for a teacher classroom management app.

## Prerequisites

- Java 21+ (project targets a recent JDK; use the version in `pom.xml`)
- Maven (`mvn`) or your IDE’s Spring Boot runner
- Docker (for Postgres)

## Quick start

### 1. Start Postgres

```bash
docker compose up -d
```

This starts PostgreSQL on `localhost:5432` with:

| Setting  | Value                 |
|----------|-----------------------|
| Database | `teacher_management`  |
| User     | `teacher`             |
| Password | `teacher`             |

Matches `src/main/resources/application.properties`.

### 2. Run the API

From this directory:

```bash
mvn spring-boot:run
```

Or run the main class `TeachersManagementApiApplication` from IntelliJ.

API base URL (local machine):

```text
http://localhost:8080
```

Flyway runs migrations on startup (including teacher ownership columns).

### 3. API docs (Swagger / OpenAPI)

Interactive docs are available after the API starts:

| Resource   | URL |
|------------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

**Try authenticated endpoints in Swagger:**

1. Open Swagger UI.
2. Expand **Auth** → `POST /api/v1/auth/login` (or register) and execute with your credentials.
3. Copy `accessToken` from the response.
4. Click **Authorize**, paste the token (without a `Bearer ` prefix), and confirm.
5. Call a protected endpoint such as `GET /api/v1/students`.

### 4. Auth smoke test (curl)

Register:

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"teacher@example.com","password":"password123","fullName":"Demo Teacher"}'
```

Login:

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"teacher@example.com","password":"password123"}'
```

Use the returned `accessToken` as a Bearer token:

```bash
TOKEN='<accessToken from login>'

curl -s http://localhost:8080/api/v1/students \
  -H "Authorization: Bearer $TOKEN"
```

Refresh (rotation):

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/refresh \
  -H 'Content-Type: application/json' \
  -d '{"refreshToken":"<refreshToken from login>"}'
```

Logout:

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/logout \
  -H 'Content-Type: application/json' \
  -d '{"refreshToken":"<refreshToken>"}'
```

Protected routes require `Authorization: Bearer <accessToken>`. Expired or invalid tokens return **401** with an `ApiErrorResponse` JSON body (not 500).

## Flutter base URL notes

Configure Dio’s `baseUrl` in the Flutter app (a private repository) based on where the API runs:

| Client                         | Base URL example                    |
|--------------------------------|-------------------------------------|
| iOS Simulator / macOS desktop  | `http://localhost:8080`             |
| Android emulator               | `http://10.0.2.2:8080`              |
| Physical device (same LAN)     | `http://<your-machine-LAN-IP>:8080` |
| Flutter web                    | `http://localhost:8080` (CORS enabled for localhost) |

CORS is configured via `app.cors.allowed-origins` (default allows localhost / 127.0.0.1 origin patterns).

Example property override:

```properties
app.cors.allowed-origins=http://localhost:*,http://127.0.0.1:*,http://10.0.2.2:*
```

## Multi-teacher ownership

Classes are scoped by `owner_id` (logged-in teacher). Students are scoped by `created_by`. Related attendance, tests, grading, and scores enforce the same ownership through the owning class or student.

## Photo uploads

Photos are **not** embedded in create/update JSON. Use multipart endpoints after the entity exists:

```bash
# Student photo (field name must be "file")
curl -X PUT "http://localhost:8080/api/v1/students/1/photo" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@./avatar.jpg"

# Class photo
curl -X PUT "http://localhost:8080/api/v1/classes/1/photo" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@./class.jpg"
```

Response includes `photoUrl` like `/media/students/<uuid>.jpg`. Flutter should display:

`{API_BASE_URL}{photoUrl}` → e.g. `http://10.0.2.2:8080/media/students/....jpg`

Files are stored under `./uploads` (gitignored). `/media/**` is public GET so `Image.network` works without a Bearer header. Upload/delete still require auth + ownership.

## Useful API prefixes

| Area        | Prefix                         |
|-------------|--------------------------------|
| Auth        | `/api/v1/auth`                 |
| Students    | `/api/v1/students`             |
| Classes     | `/api/v1/classes`              |
| Media       | `/media/**` (GET uploaded files) |
| Attendance  | `/api/v1/.../attendance`       |
| Tests       | `/api/v1/tests`                |
| Grading     | `/api/v1/grading-*` / classes  |
| Scores      | `/api/v1/student-scores`       |

## Dev credentials warning

JWT secret and DB password in `application.properties` are for local development only. Move them to environment variables before any shared or production deploy.
