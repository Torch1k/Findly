# Findly — DevSecOps

Findly is a system for recruiters to manage candidates and vacancies. This branch contains the new service-based Java implementation for the DevSecOps final project.

The original JavaFX version is kept separately and is not overwritten.

## Architecture

- **Candidates Service** — candidate profiles, search and candidate-to-vacancy assignment.
- **Vacancies Service** — job vacancies, candidate links and vacancy requirements.
- **Notifications Service** — receives messages over HTTP and writes them to application logs.
- **API Gateway (Nginx)** — planned single entry point for API requests.
- **PostgreSQL 16** — one database container with separate schemas and persistent volume `db_data`.

## Current progress

- [x] Architecture and project plan prepared.
- [x] Candidates Service API and PostgreSQL CRUD; persistence checked locally after application restart.
- [x] Vacancies Service API and PostgreSQL CRUD; persistence checked locally after application restart.
- [x] Notifications Service API and console logging; a test notification was sent locally.
- [x] Candidates and Vacancies send create, update and delete events to Notifications Service over HTTP.
- [x] Candidates checks vacancy IDs through Vacancies Service over HTTP.
- [x] Vacancies requests candidates from Candidates Service and detaches them before deleting a vacancy.
- [ ] Run the complete cross-service scenario locally.
- [ ] Add Nginx API Gateway and full Docker Compose stack.
- [ ] Finish C4 exports, screenshots and final evidence.

## PostgreSQL

From the repository root:

```bash
docker compose up -d db
docker compose ps
```

Wait until the database status is `healthy`.

## Run services locally in IntelliJ IDEA

Open each service folder separately as a Maven project, select JDK 27, reload Maven and run its Maven goal **Plugins → Spring Boot → spring-boot:run**.

Start the services in this order:
1. Notifications Service (port 8083).
2. Vacancies Service (port 8082).
3. Candidates Service (port 8081).

| Service | Port | Health check |
|---|---:|---|
| Candidates Service | 8081 | `http://localhost:8081/api/health` |
| Vacancies Service | 8082 | `http://localhost:8082/api/health` |
| Notifications Service | 8083 | `http://localhost:8083/api/notifications/health` |

Both Candidates and Vacancies use the same PostgreSQL database `app`, with their own schemas. They do not share tables or database foreign keys. Instead, they check and update the vacancy relationship through HTTP requests.

Notifications are not saved to PostgreSQL; they are written to the Notifications Service console. Later, when running in Docker, they can be viewed using `docker compose logs -f notification-service`.

## Service-to-service API calls

- Candidates Service checks a non-empty `vacancyId` using `GET /api/internal/vacancies/{id}/exists` in Vacancies Service.
- Vacancies Service gets linked candidates from `GET /api/internal/candidates/by-vacancy/{vacancyId}`.
- Before deleting a vacancy, Vacancies Service calls `DELETE /api/internal/candidates/vacancy/{vacancyId}`. Candidates Service clears that vacancy ID from the affected candidates.
- Candidates and Vacancies send event notifications to `POST /api/notifications`.

The public endpoint `GET /api/vacancies/{id}/candidates` returns the candidates linked to a vacancy.

## Example API requests

Open the files in `requests/`:
- `candidates.http`
- `vacancies.http`
- `notifications.http`
- `health.http`

The examples can be run from IntelliJ IDEA's HTTP client or copied into curl/Postman. Replace the sample IDs with real IDs returned by the create requests.

## Configuration

Service addresses and database settings can be changed through environment variables:
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `SERVER_PORT`
- `NOTIFICATION_SERVICE_URL`
- `VACANCY_SERVICE_URL`
- `CANDIDATE_SERVICE_URL`

For this local educational setup, Compose uses the sample password `1234`. Change it before using the system outside a local classroom/demo environment. The real `.env` file is ignored by Git.
