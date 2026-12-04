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
- [x] Candidates CRUD API and PostgreSQL connection configuration.
- [x] PostgreSQL Compose service and persistent volume.
- [ ] Verify Candidates Service with PostgreSQL on the user's computer.
- [ ] Vacancies Service.
- [ ] Notifications Service and HTTP communication.
- [ ] API Gateway and full Docker Compose stack.
- [ ] C4 exports, API examples and final evidence.

## Start the database

From the repository root:

```bash
docker compose up -d db
docker compose ps
```

Then open `candidate-service` in IntelliJ IDEA using JDK 27, reload Maven and run `CandidateServiceApplication`.

The PostgreSQL connection settings can be overridden with environment variables:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `SERVER_PORT`

For this local educational setup, Compose uses the sample password `1234`. Change it before using the system outside a local classroom/demo environment. The real `.env` file is ignored by Git.

## Check

- Health: `GET http://localhost:8081/api/health`
- Candidates: `GET http://localhost:8081/api/candidates`

More details and example requests are in `candidate-service/README.md` and `requests/candidates.http`.
