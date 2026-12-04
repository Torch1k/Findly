# Candidates Service — stage 1

This first stage exposes a health-check API only. Candidate data, PostgreSQL and CRUD will be added next. This allows us to check that the separate Java application starts before adding more moving parts.

## Technologies
- Java 27
- Spring Boot 4.2.0
- Spring MVC
- Maven

## Open in IntelliJ IDEA
1. Choose **File → Open**.
2. Select this `candidate-service` folder (the folder containing `pom.xml`).
3. Set Project SDK to JDK 27 in **File → Project Structure → Project → SDK**.
4. Open `pom.xml` and reload Maven dependencies if IntelliJ asks.

## Run
Open `CandidateServiceApplication.java` and click the green Run triangle next to `main`.

## Check
Open `http://localhost:8081/api/health`.

Expected response:

```json
{
  "status": "UP",
  "service": "candidate-service"
}
```

## Run tests
Use the Maven tool window → Lifecycle → test, or run `mvn test` in this folder.

## Docker
From this folder:

```bash
docker build -t findly-candidate-service .
docker run --rm -p 8081:8081 findly-candidate-service
```

This stage does not store candidates yet. PostgreSQL and CRUD are added after the health-check launch is confirmed.
