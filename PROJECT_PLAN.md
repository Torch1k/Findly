# Findly DevSecOps — project plan

## Goal
Adapt the original Findly recruiter application to the DevSecOps assignment without changing its individual topic. The new implementation consists of three independent Java API services, one API Gateway and one PostgreSQL database.

## Services
1. **Candidates Service** — manages candidate data, validates vacancy IDs through HTTP, and notifies the Notifications Service after changes.
2. **Vacancies Service** — manages vacancies, requests related candidates from Candidates Service, and asks it to clear candidate assignments when a vacancy is deleted.
3. **Notifications Service** — accepts internal HTTP notifications and writes readable messages to the console.

## Infrastructure
- Nginx API Gateway — external entry point at `localhost:8080`.
- PostgreSQL 16 — one database named `app`, persistent Docker volume `db_data`.
- Java 27, Spring Boot 4.2.0, Maven, Docker and Docker Compose.
- Every Java service and the Gateway will have its own Dockerfile.

## API routes
- Candidates: `GET/POST /api/candidates`, `GET/PUT/DELETE /api/candidates/{id}`, `GET /api/candidates/search?query=...`.
- Vacancies: `GET/POST /api/vacancies`, `GET/PUT/DELETE /api/vacancies/{id}`.
- Vacancies internal endpoint: `GET /api/internal/vacancies/{id}/exists`.
- Notifications: `POST /api/notifications`, `GET /api/notifications/health`.
- Further internal routes will be added to retrieve or detach candidates and send notifications.

## Database ownership
- Candidates Service owns the `candidates` schema.
- Vacancies Service owns the `vacancies` schema.
- Both use the same PostgreSQL database container and database `app`.
- A candidate stores `vacancyId` as an ID value. The existence of a vacancy is checked over HTTP; services do not share database foreign keys.
- Notifications are written to service logs; a notification table is not required for this educational project.

## Original Findly code reuse
The old `Candidate` and `Vacancy` models and existing validation/search rules are the starting point. JavaFX screens, CSS, ObservableLists and JSON storage are not copied as-is because the new version exposes REST APIs instead of a desktop UI.

## Implementation stages
1. Start Candidates Service and verify its health endpoint.
2. Add candidate model, PostgreSQL and CRUD. **Completed and tested locally, including persistence after restart.**
3. Add Vacancies Service and CRUD. **Implemented; local verification is next.**
4. Add Notifications Service.
5. Connect services over HTTP.
6. Add Nginx Gateway.
7. Complete Dockerfiles and Docker Compose with PostgreSQL volume.
8. Test the complete vacancy/candidate scenario and data persistence.
9. Finish C4 diagrams, README, API examples and screenshots.

We will verify each stage before moving to the next.
