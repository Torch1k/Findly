# Candidates Service

This service manages Findly candidate profiles.

## What it can do
- Show all candidates.
- Show one candidate by ID.
- Add a candidate.
- Edit a candidate.
- Delete a candidate.
- Search candidates by name, specialization or skill.
- Store candidate data in PostgreSQL.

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

This starts only the database. It does not start the Java service yet.

Check the database container:

```bash
docker compose ps
```

## Run the Java service
In IntelliJ IDEA, open `CandidateServiceApplication.java` and click the green Run triangle next to `main`.

The service uses these local settings by default:
- Address: `jdbc:postgresql://localhost:5432/app`
- Database: `app`
- User: `postgres`
- Password: `1234`

These values are for the local educational setup. They can be changed through environment variables.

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
