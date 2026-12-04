# Candidates Service

This service manages Findly candidate profiles.

## What it can do
- Show all candidates.
- Show one candidate by ID.
- Add a candidate.
- Edit a candidate.
- Delete a candidate.
- Search candidates by name, specialization or skill.
- Check a vacancy ID through an HTTP request to Vacancies Service before saving the candidate.
- Return a limited candidate list to Vacancies Service and detach candidates from a deleted vacancy.
- Store candidate data in PostgreSQL.
- Send candidate-created, candidate-updated and candidate-deleted events to Notifications Service over HTTP.

## Technologies
- Java 27
- Spring Boot 4.2.0
- Spring MVC (REST API)
- Spring Data JPA
- PostgreSQL 16
- Maven

## Open in IntelliJ IDEA
1. Choose **File → Open**.
2. Select the `candidate-service` folder (the folder containing `pom.xml`).
3. Make sure Project SDK is JDK 27.
4. Open `pom.xml` and click **Load Maven Changes** if IntelliJ shows that message.

## Start PostgreSQL
Open a terminal in the main project folder — the folder containing `docker-compose.yml` — and run:

```bash
docker compose up -d db
```

This starts only the database. It does not start the Java services yet.

## Run the services locally
Start Notifications Service first on port 8083, then Vacancies Service on port 8082, and finally Candidates Service on port 8081.

In IntelliJ IDEA, open `CandidateServiceApplication.java` and click the green Run triangle next to `main`.

Default local settings:
- Database URL: `jdbc:postgresql://localhost:5432/app`
- Database: `app`
- User: `postgres`
- Password: `1234`
- Notifications URL: `http://localhost:8083`
- Vacancies URL: `http://localhost:8082`

These values are for the local educational setup. Set `NOTIFICATION_SERVICE_URL` or `VACANCY_SERVICE_URL` to change service addresses.

If Vacancies Service is unavailable, creating or updating a candidate with a non-empty `vacancyId` returns HTTP 503. If the vacancy ID does not exist, the API returns HTTP 400. Candidate operations without a vacancy link still work.

## Check the API
Open `requests/candidates.http` in IntelliJ IDEA and run the requests one by one using the green arrows.

You can also check health in a browser:

`http://localhost:8081/api/health`

## Main API routes
| Method | Address | What it does |
|---|---|---|
| GET | `/api/candidates` | Shows all candidates |
| GET | `/api/candidates/{id}` | Shows one candidate |
| GET | `/api/candidates/search?query=java` | Searches candidates |
| POST | `/api/candidates` | Adds a candidate |
| PUT | `/api/candidates/{id}` | Edits a candidate |
| DELETE | `/api/candidates/{id}` | Deletes a candidate |

## Stop PostgreSQL
```bash
docker compose stop db
```

Do not use `docker compose down -v` when you want to keep your data. The `-v` option deletes the database volume.
