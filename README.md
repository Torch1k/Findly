# Findly — DevSecOps

Findly is a recruiter workspace for managing candidates and vacancies. This repository branch implements the service-based DevSecOps version and its web client. The earlier JavaFX prototype is kept separately and is not overwritten.

## Architecture

The Docker Compose application contains six containers:

- **Frontend** — React + TypeScript, built with Vite and served by Nginx on `http://localhost:3000`.
- **API Gateway** — Nginx, the public API entry point on `http://localhost:8080`.
- **Candidates Service** — Java + Spring Boot; candidate profiles, search and vacancy assignment.
- **Vacancies Service** — Java + Spring Boot; vacancy profiles and candidate links.
- **Notifications Service** — Java + Spring Boot; receives HTTP events and writes them to application logs.
- **PostgreSQL 16** — database `app`, separate `candidates` and `vacancies` schemas, persistent named volume `db_data`.

The browser calls the frontend Nginx. Its `/api` reverse-proxy location forwards requests to the API Gateway, which routes them to the relevant service. Internal service-to-service communication uses HTTP over the Docker network.

## C4 architecture

The editable diagrams.net source is [docs/architecture.drawio](docs/architecture.drawio). It contains **Context**, **Container** and **Component** views, including the React frontend and both Nginx entry points.

Exports:
- [PNG overview](docs/architecture.png)
- [PDF with the three C4 views](docs/architecture.pdf)

Open the editable source with [diagrams.net](https://app.diagrams.net/).

## Start the complete system

Requirements: Docker Desktop with Docker Compose.

From the repository root:

```bash
cp .env.example .env
docker compose up --build -d
docker compose ps
```

Open:
- Web application: **http://localhost:3000**
- API Gateway: **http://localhost:8080**
- Gateway health: `http://localhost:8080/health`

Wait until PostgreSQL, API Gateway and Frontend report `healthy`. The Java services should report `Up`.

To stop containers without deleting saved data:

```bash
docker compose down
```

Do **not** add `-v` if you want to keep PostgreSQL data; `docker compose down -v` removes the named database volume.

## Web application

The React interface supports:
- Dashboard with live candidate and vacancy totals.
- Candidate list and search.
- Vacancy list and search.
- Create, edit and delete candidates.
- Create, edit and delete vacancies.
- Candidate-to-vacancy assignment through the existing API.

The frontend uses the same REST endpoints exposed by the API Gateway; it does not connect directly to PostgreSQL.

For local frontend development:

```bash
cd frontend
npm ci
npm run dev
```

The Vite development server runs on `http://localhost:5173` and proxies `/api` requests to `http://localhost:8080`.

Production Docker frontend is served on port `3000`.

## API Gateway and health checks

| Component | Method / URL |
|---|---|
| Gateway | `GET http://localhost:8080/health` |
| Candidates Service | `GET http://localhost:8080/health/candidates` |
| Vacancies Service | `GET http://localhost:8080/health/vacancies` |
| Notifications Service | `GET http://localhost:8080/health/notifications` |

Main API routes through Nginx:

| Method | Route | Description |
|---|---|---|
| GET | `/api/candidates` | List candidates |
| POST | `/api/candidates` | Create candidate |
| GET | `/api/candidates/{id}` | Get candidate |
| PUT | `/api/candidates/{id}` | Update candidate |
| DELETE | `/api/candidates/{id}` | Delete candidate |
| GET | `/api/candidates/search?query=java` | Search candidates |
| GET | `/api/vacancies` | List vacancies |
| POST | `/api/vacancies` | Create vacancy |
| GET | `/api/vacancies/{id}` | Get vacancy |
| PUT | `/api/vacancies/{id}` | Update vacancy |
| DELETE | `/api/vacancies/{id}` | Detach assigned candidates and delete vacancy |
| GET | `/api/vacancies/{id}/candidates` | List candidates assigned to vacancy |
| POST | `/api/notifications` | Send a test notification |

## Service-to-service communication

- Candidates Service checks a non-empty `vacancyId` using `GET /api/internal/vacancies/{id}/exists` in Vacancies Service.
- Vacancies Service obtains linked candidates from `GET /api/internal/candidates/by-vacancy/{vacancyId}`.
- Before deleting a vacancy, Vacancies Service calls `DELETE /api/internal/candidates/vacancy/{vacancyId}`; Candidates Service clears that vacancy ID from affected candidates.
- Candidates and Vacancies send event notifications to Notifications Service using HTTP.

## Verified scenarios

The following checks have been performed locally:

1. All six Docker Compose containers started. PostgreSQL, API Gateway and Frontend reported `healthy`.
2. Gateway and all three service health endpoints returned HTTP 200.
3. Candidate and vacancy API operations were tested through the Gateway.
4. A candidate was created from the Docker-hosted web UI and verified with a SQL query in PostgreSQL.
5. The same candidate was edited through the web UI; the updated value was confirmed in PostgreSQL.
6. The test candidate was deleted through the web UI; a SQL count query returned zero.
7. A vacancy was created and edited through the web UI; both values were confirmed in PostgreSQL.
8. The test vacancy was deleted through the web UI; a SQL count query returned zero.
9. PostgreSQL record counts were checked before and after `docker compose down` followed by `docker compose up -d`; the data persisted.

The repository evidence folder contains screenshots of the backend checks. Add the final frontend-specific screenshots listed in [docs/evidence/README.md](docs/evidence/README.md) before submission.

## Continuous Integration

GitHub Actions workflow: [Findly Services CI](.github/workflows/candidate-service.yml).

The workflow checks:
- Candidates Service — Maven `clean verify`.
- Vacancies Service — Maven `clean verify`.
- Notifications Service — Maven `clean verify`.
- Frontend — `npm ci` and `npm run build`.
- Docker Compose — `docker compose config --quiet`.

It runs for pushes to `devsecops` and `web-frontend`, and for pull requests targeting `devsecops`.

## API request examples

The `requests/` folder contains runnable IntelliJ HTTP Client examples:
- `candidates.http`
- `vacancies.http`
- `notifications.http`
- `health.http`

Replace sample IDs with IDs returned by create requests.

## Configuration

Database and service settings are supplied through environment variables:
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `SERVER_PORT`
- `NOTIFICATION_SERVICE_URL`
- `VACANCY_SERVICE_URL`
- `CANDIDATE_SERVICE_URL`
- `POSTGRES_PASSWORD`

The example environment file uses a simple password suitable only for a local coursework demonstration. The real `.env` file is ignored by Git and must not be committed.
