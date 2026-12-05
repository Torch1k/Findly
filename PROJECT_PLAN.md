# Findly DevSecOps — project plan

## Goal
Adapt the original Findly recruiter application to the DevSecOps assignment without changing its individual topic. The new implementation consists of three independent Java API services, one API Gateway and one PostgreSQL database.

## Services
1. **Candidates Service** — manages candidate data, validates vacancy IDs through HTTP, exposes internal endpoints for candidate-to-vacancy links, and notifies the Notifications Service after changes.
2. **Vacancies Service** — manages vacancies, requests related candidates from Candidates Service, and asks it to clear candidate assignments when a vacancy is deleted.
3. **Notifications Service** — accepts internal HTTP notifications and writes readable messages to the console.

## Infrastructure
- Nginx API Gateway — public entry point at `localhost:8080`, routes requests to the three Java services.
- PostgreSQL 16 — one database named `app`, separate `candidates` and `vacancies` schemas, persistent Docker volume `db_data`.
- Docker network `findly-network` for service-to-service traffic.
- Java 27, Spring Boot 4.2.0, Maven, Docker and Docker Compose.
- Each Java service and API Gateway has its own Dockerfile.

## API routes
- Candidates: `GET/POST /api/candidates`, `GET/PUT/DELETE /api/candidates/{id}`, `GET /api/candidates/search?query=...`.
- Candidates internal: `GET /api/internal/candidates/by-vacancy/{vacancyId}`, `DELETE /api/internal/candidates/vacancy/{vacancyId}`.
- Vacancies: `GET/POST /api/vacancies`, `GET/PUT/DELETE /api/vacancies/{id}`, `GET /api/vacancies/{id}/candidates`.
- Vacancies internal: `GET /api/internal/vacancies/{id}/exists`.
- Notifications: `POST /api/notifications`, `GET /api/notifications/health`.
- Gateway health: `GET /health`, `GET /health/candidates`, `GET /health/vacancies`, `GET /health/notifications`.

## Database ownership
- Candidates Service owns the `candidates` schema.
- Vacancies Service owns the `vacancies` schema.
- Both use the same PostgreSQL database container and database `app`.
- A candidate stores `vacancyId` as an ID value. Candidates Service checks the ID through Vacancies Service over HTTP; services do not share database foreign keys.
- When a vacancy is deleted, Vacancies Service asks Candidates Service over HTTP to clear matching `vacancyId` values before deleting its own record.
- Notifications are written to service logs; a notification table is not required for this educational project.

## Original Findly code reuse
The old `Candidate` and `Vacancy` models and existing validation/search rules are the starting point. JavaFX screens, CSS, ObservableLists and JSON storage are not copied as-is because the new version exposes REST APIs instead of a desktop UI.

## Implementation stages
1. Candidates Service and PostgreSQL CRUD. **Completed; persistence checked locally.**
2. Vacancies Service and PostgreSQL CRUD. **Completed; persistence checked locally.**
3. Notifications Service. **Completed; notification endpoint and logging checked.**
4. Connect all services over HTTP. **Completed; cross-service calls and notifications verified.**
5. Add Nginx API Gateway. **Completed; Gateway routes and health endpoints returned HTTP 200 in the Compose environment.**
6. Complete Dockerfiles and Docker Compose with PostgreSQL volume. **Completed; all five containers built and started locally, PostgreSQL and Gateway healthy.**
7. Test the complete vacancy/candidate scenario and data persistence. **Completed in Docker Compose: vacancy and candidate created, candidate listed through Vacancies Service, notifications logged, vacancy deleted and candidate assignment cleared while the candidate remained stored.**
8. Documentation and diagrams. **README and project plan updated; C4 Context, Container and Component pages are present in `docs/architecture.drawio`. Final submission screenshots still need to be captured.**

## Verification notes
- GitHub Actions workflow `.github/workflows/candidate-service.yml` builds and tests all three Maven services and validates the Compose configuration.
- The full Docker image build and multi-container runtime were tested locally with `docker compose up --build -d`.
- The successful end-to-end checks are documented in the root `README.md`.
