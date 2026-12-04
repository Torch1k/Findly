# Findly — DevSecOps

Findly is a system for recruiters to manage candidates and vacancies. This branch contains the new service-based Java implementation for the DevSecOps final project.

The original JavaFX version is kept separately and is not overwritten.

## Architecture

- **Candidates Service** — candidate profiles, search and candidate-to-vacancy assignment.
- **Vacancies Service** — job vacancies and their requirements.
- **Notifications Service** — receives internal HTTP messages and writes them to application logs.
- **API Gateway (Nginx)** — one entry point for API requests.
- **PostgreSQL 16** — one database container with separate schemas and persistent volume `db_data`.

## Current progress

- [x] Architecture and project plan prepared.
- [x] Candidates Service health-check API.
- [x] Candidates CRUD API and PostgreSQL connection.
- [x] PostgreSQL Compose service and persistent volume.
- [x] Candidates Service tested locally; candidate data remains after an application restart.
- [x] Vacancies Service CRUD API and PostgreSQL configuration added to the repository.
- [ ] Verify Vacancies Service locally.
- [ ] Notifications Service and HTTP communication.
- [ ] Complete service-to-service interaction.
- [ ] API Gateway and full Docker Compose stack.
- [ ] C4 exports, API examples and final evidence.

## Start the database

From the repository root:

```bash
docker compose up -d db
docker compose ps
```

Wait until the database status is `healthy`.

## Run Candidates Service

Open `candidate-service` in IntelliJ IDEA using JDK 27, reload Maven and run its Maven goal `spring-boot:run`.

- Health: `GET http://localhost:8081/api/health`
- Candidates: `GET http://localhost:8081/api/candidates`

## Run Vacancies Service

Keep the same PostgreSQL container running. Open `vacancy-service` as a Maven project in IntelliJ IDEA and run its Maven goal `spring-boot:run`.

- Health: `GET http://localhost:8082/api/health`
- Vacancies: `GET http://localhost:8082/api/vacancies`
- Check a vacancy ID (internal route): `GET http://localhost:8082/api/internal/vacancies/{id}/exists`

More details and example requests are in the individual service README files and in `requests/`.

## Configuration

Database and service ports can be overridden with environment variables:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `SERVER_PORT`

For this local educational setup, Compose uses the sample password `1234`. Change it before using the system outside a local classroom/demo environment. The real `.env` file is ignored by Git.
