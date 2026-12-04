# Vacancies Service

This service manages Findly job vacancies.

## What it can do
- Show all vacancies.
- Show one vacancy by ID.
- Add a vacancy.
- Edit a vacancy.
- Delete a vacancy.
- Answer internal HTTP requests that check whether a vacancy ID exists.
- Ask Candidates Service for candidates linked to a vacancy.
- Detach linked candidates through HTTP before a vacancy is deleted.
- Store vacancy data in PostgreSQL.
- Send vacancy-created, vacancy-updated and vacancy-deleted events to Notifications Service over HTTP.

## Technologies
- Java 27
- Spring Boot 4.2.0
- Spring MVC (REST API)
- Spring Data JPA
- PostgreSQL 16
- Maven

## Open in IntelliJ IDEA
1. Choose **File → Open**.
2. Select the `vacancy-service` folder (the folder containing `pom.xml`).
3. Make sure Project SDK is JDK 27.
4. Open `pom.xml` and click **Load Maven Changes** if IntelliJ asks.

## Start PostgreSQL
Open a terminal in the main project folder — the folder containing `docker-compose.yml` — and run:

```bash
docker compose up -d db
```

The same PostgreSQL container is used by Candidates Service and Vacancies Service. This service stores its own tables in the `vacancies` schema.

## Run the services locally
Start services in this order:
1. Notifications Service on port 8083.
2. Candidates Service on port 8081.
3. Vacancies Service on port 8082.

Open `VacancyServiceApplication.java` and use the Maven tool window → Plugins → Spring Boot → `spring-boot:run`, or run the main method after Maven imports the project.

Local settings:
- Database URL: `jdbc:postgresql://localhost:5432/app`
- Database: `app`
- User: `postgres`
- Password: `1234`
- Notifications URL: `http://localhost:8083`
- Candidates URL: `http://localhost:8081`

Set `NOTIFICATION_SERVICE_URL` and `CANDIDATE_SERVICE_URL` to change service addresses. If Candidates Service is unavailable, listing candidates or deleting a vacancy returns HTTP 503; deletion is stopped so candidate links are not left behind.

## Check
- Health: `GET http://localhost:8082/api/health`
- Vacancies: `GET http://localhost:8082/api/vacancies`
- Candidates for a vacancy: `GET http://localhost:8082/api/vacancies/{id}/candidates`
- Internal vacancy check: `GET http://localhost:8082/api/internal/vacancies/{id}/exists`

## Main API routes
| Method | Address | What it does |
|---|---|---|
| GET | `/api/vacancies` | Shows all vacancies |
| GET | `/api/vacancies/{id}` | Shows one vacancy |
| GET | `/api/vacancies/{id}/candidates` | Lists candidates linked to a vacancy |
| POST | `/api/vacancies` | Adds a vacancy |
| PUT | `/api/vacancies/{id}` | Edits a vacancy |
| DELETE | `/api/vacancies/{id}` | Detaches candidates and deletes the vacancy |

See `../requests/vacancies.http` for example requests.
