# Findly — DevSecOps

Findly is a system for recruiters to manage candidates and vacancies. This branch contains the new service-based Java implementation for the DevSecOps final project.

The original JavaFX version is kept separately and is not overwritten.

## Architecture

- **Candidates Service** — candidate profiles, search and candidate-to-vacancy assignment.
- **Vacancies Service** — job vacancies and their requirements.
- **Notifications Service** — receives messages over HTTP and writes them to application logs.
- **API Gateway (Nginx)** — one entry point for API requests.
- **PostgreSQL 16** — one database container with separate schemas and persistent volume `db_data`.

## Current progress

- [x] Architecture and project plan prepared.
- [x] Candidates Service API and PostgreSQL CRUD; persistence checked locally after application restart.
- [x] Vacancies Service API and PostgreSQL CRUD; persistence checked locally after application restart.
- [x] Notifications Service API and console logging added to the repository.
- [ ] Verify Notifications Service locally.
- [ ] Connect the three services to each other over HTTP.
- [ ] Add API Gateway and full Docker Compose stack.
- [ ] Finish C4 exports, API examples and final evidence.

## PostgreSQL

From the repository root:

```bash
docker compose up -d db
docker compose ps
```

Wait until the database status is `healthy`.

## Run services locally in IntelliJ IDEA

Open each service folder separately as a Maven project, select JDK 27, reload Maven and run its Maven goal **Plugins → Spring Boot → spring-boot:run**.

| Service | Port | Health check |
|---|---:|---|
| Candidates Service | 8081 | `http://localhost:8081/api/health` |
| Vacancies Service | 8082 | `http://localhost:8082/api/health` |
| Notifications Service | 8083 | `http://localhost:8083/api/notifications/health` |

Both Candidates and Vacancies use the same PostgreSQL database `app`, with their own schemas.

Notifications are not saved to PostgreSQL; they are written to the service console. Later, when running in Docker, they can be viewed using `docker compose logs -f notification-service`.

## Example API requests

Open the files in `requests/`:
- `candidates.http`
- `vacancies.http`
- `notifications.http`

The examples can be run from IntelliJ IDEA's HTTP client or copied into curl/Postman.

## Configuration

Database and service ports are controlled through environment variables such as `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `SERVER_PORT`.

For this local educational setup, Compose uses the sample password `1234`. Change it before using the system outside a local classroom/demo environment. The real `.env` file is ignored by Git.
