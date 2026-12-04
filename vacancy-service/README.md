# Vacancies Service

This service manages Findly job vacancies.

## What it can do
- Show all vacancies.
- Show one vacancy by ID.
- Add a vacancy.
- Edit a vacancy.
- Delete a vacancy.
- Answer internal HTTP requests that check whether a vacancy ID exists.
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
Start Notifications Service first on port 8083, then start Vacancies Service on port 8082.

Open `VacancyServiceApplication.java` and use the Maven tool window → Plugins → Spring Boot → `spring-boot:run`, or run the main method after Maven imports the project.

Local settings:
- Database URL: `jdbc:postgresql://localhost:5432/app`
- Database: `app`
- User: `postgres`
- Password: `1234`
- Notifications URL: `http://localhost:8083`

Set `NOTIFICATION_SERVICE_URL` to change the Notifications Service address. If Notifications Service is unavailable, vacancy operations still work; a warning is written to the Vacancies Service console.

## Check
- Health: `GET http://localhost:8082/api/health`
- Vacancies: `GET http://localhost:8082/api/vacancies`
- Internal vacancy check: `GET http://localhost:8082/api/internal/vacancies/{id}/exists`

## Main API routes
| Method | Address | What it does |
|---|---|---|
| GET | `/api/vacancies` | Shows all vacancies |
| GET | `/api/vacancies/{id}` | Shows one vacancy |
| POST | `/api/vacancies` | Adds a vacancy |
| PUT | `/api/vacancies/{id}` | Edits a vacancy |
| DELETE | `/api/vacancies/{id}` | Deletes a vacancy |

See `../requests/vacancies.http` for example requests.
