# Findly — DevSecOps

Findly is a system for recruiters to manage candidates and vacancies. This branch contains the service-based Java implementation for the DevSecOps final project.

The original JavaFX version is kept separately and is not overwritten.

## Architecture

- **Candidates Service** — candidate profiles, search and candidate-to-vacancy assignment.
- **Vacancies Service** — job vacancies, candidate links and vacancy requirements.
- **Notifications Service** — receives messages over HTTP and writes them to application logs.
- **API Gateway (Nginx)** — the single public entry point for API requests on port 8080.
- **PostgreSQL 16** — one database container with separate `candidates` and `vacancies` schemas and persistent volume `db_data`.

The C4 source diagram is available in [docs/architecture.drawio](docs/architecture.drawio). It contains three pages: **Context**, **Container** and **Component**. Open it with [diagrams.net](https://app.diagrams.net/) to view or export the diagrams.

## Project status

- [x] Candidates Service API, PostgreSQL CRUD and persistence.
- [x] Vacancies Service API, PostgreSQL CRUD and persistence.
- [x] Notifications Service API and application logging.
- [x] HTTP communication between Candidates, Vacancies and Notifications services.
- [x] Nginx API Gateway and Docker Compose configuration.
- [x] Complete Docker Compose stack built and started locally.
- [x] Gateway health routes and service-to-service integration verified locally.
- [x] C4 Context, Container and Component diagram source prepared.
- [ ] Capture and attach final evidence screenshots for submission.

## Start the complete system with Docker Compose

Make sure Docker Desktop is running. Open a terminal in the repository root — the folder containing `docker-compose.yml`.

Create your local environment file from the example:

```bash
cp .env.example .env
```

The example uses a simple password for a local coursework demonstration. Change it before using the system outside a classroom/demo environment. The real `.env` file is ignored by Git.

Build and start all containers:

```bash
docker compose up --build -d
```

Check container status:

```bash
docker compose ps
```

Wait until PostgreSQL shows `healthy`. The Java services need a little more time on their first start while Spring Boot initializes.

Follow all application logs:

```bash
docker compose logs -f
```

Follow only notification messages:

```bash
docker compose logs -f notification-service
```

Stop the containers without deleting saved data:

```bash
docker compose down
```

Do not use `docker compose down -v` when you want to keep your data. The `-v` option deletes the database volume.

## API Gateway

After the containers start, use the Gateway address `http://localhost:8080`. The Java services are available inside the Docker network and are not published directly to the host.

| Service | Gateway health check |
|---|---|
| Gateway | `GET http://localhost:8080/health` |
| Candidates Service | `GET http://localhost:8080/health/candidates` |
| Vacancies Service | `GET http://localhost:8080/health/vacancies` |
| Notifications Service | `GET http://localhost:8080/health/notifications` |

Main API routes through Nginx:

| Method | Address | What it does |
|---|---|---|
| GET | `/api/candidates` | Shows all candidates |
| POST | `/api/candidates` | Adds a candidate |
| GET | `/api/candidates/{id}` | Shows one candidate |
| PUT | `/api/candidates/{id}` | Updates a candidate |
| DELETE | `/api/candidates/{id}` | Deletes a candidate |
| GET | `/api/candidates/search?query=java` | Searches candidates |
| GET | `/api/vacancies` | Shows all vacancies |
| POST | `/api/vacancies` | Adds a vacancy |
| GET | `/api/vacancies/{id}` | Shows one vacancy |
| PUT | `/api/vacancies/{id}` | Updates a vacancy |
| DELETE | `/api/vacancies/{id}` | Detaches candidates and deletes the vacancy |
| GET | `/api/vacancies/{id}/candidates` | Lists candidates linked to a vacancy |
| POST | `/api/notifications` | Sends a test notification |

## Service-to-service API calls

- Candidates Service checks a non-empty `vacancyId` using `GET /api/internal/vacancies/{id}/exists` in Vacancies Service.
- Vacancies Service gets linked candidates from `GET /api/internal/candidates/by-vacancy/{vacancyId}`.
- Before deleting a vacancy, Vacancies Service calls `DELETE /api/internal/candidates/vacancy/{vacancyId}`. Candidates Service clears that vacancy ID from the affected candidates.
- Candidates and Vacancies send event notifications to `POST /api/notifications`.

## Verified Docker Compose scenario

The complete stack was built and run locally with Docker Compose. The following end-to-end scenario was verified through the Nginx Gateway:

1. All five containers started; PostgreSQL and the Gateway reported healthy status.
2. Gateway and all three service health endpoints returned `HTTP 200`.
3. Creating a vacancy returned `HTTP 201 Created`.
4. Creating a candidate linked to that vacancy returned `HTTP 201 Created`.
5. Requesting the vacancy's candidates returned `HTTP 200` and the created candidate.
6. Notifications Service logs contained `VACANCY_CREATED` and `CANDIDATE_CREATED` events.
7. Deleting the vacancy returned `HTTP 204 No Content`.
8. Fetching the candidate afterwards returned `HTTP 200`; the candidate remained in the database and its `vacancyId` was `null`.

## Continuous Integration

GitHub Actions workflow: [Findly Services CI](.github/workflows/candidate-service.yml).

The workflow runs on pushes to the `devsecops` branch and checks:
- Candidates Service — `mvn clean verify`.
- Vacancies Service — `mvn clean verify`.
- Notifications Service — `mvn clean verify`.
- Docker Compose configuration — `docker compose config --quiet`.

The Docker images and full multi-container runtime were additionally built and tested locally; the CI Compose job validates the Compose configuration.

## Run services locally in IntelliJ IDEA

For local development without Dockerized Java services, start PostgreSQL with `docker compose up -d db`, then open each service folder separately as a Maven project, select JDK 27, reload Maven and run its Maven goal **Plugins → Spring Boot → spring-boot:run**.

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
- `POSTGRES_PASSWORD`

For this local educational setup, Compose uses the sample password `1234`. Change it before using the system outside a local classroom/demo environment. The real `.env` file is ignored by Git.
