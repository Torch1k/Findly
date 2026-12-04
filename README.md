# Findly — DevSecOps version

Findly is a system for recruiters to manage candidates and vacancies. This branch contains the new service-based Java implementation for the DevSecOps final project.

The original JavaFX project is kept separately and is not overwritten.

## Architecture

- **Candidates Service** — candidate profiles, search and candidate-to-vacancy assignment.
- **Vacancies Service** — job vacancies and their requirements.
- **Notifications Service** — receives internal HTTP messages and writes them to application logs.
- **API Gateway (Nginx)** — one entry point for API requests.
- **PostgreSQL 16** — shared database container with separate data schemas and persistent volume.

## Current progress

- [x] Architecture and project plan prepared locally.
- [x] First Candidates Service milestone: health-check endpoint.
- [ ] Candidate CRUD and PostgreSQL.
- [ ] Vacancies Service.
- [ ] Notifications Service and HTTP communication.
- [ ] API Gateway and Docker Compose.
- [ ] C4 diagrams, API examples and final evidence.

## First service check

Open `candidate-service` in IntelliJ IDEA with JDK 27, reload Maven and run `CandidateServiceApplication`.

Request:

```http
GET http://localhost:8081/api/health
```

Expected response:

```json
{
  "status": "UP",
  "service": "candidate-service"
}
```

See `candidate-service/README.md` for beginner-friendly launch instructions.
