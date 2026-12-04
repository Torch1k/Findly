# Notifications Service

This service receives messages from other Findly services and writes them to the application console log.

## What it does
- Accepts notification messages over HTTP.
- Checks that source, event type and message are provided.
- Writes each accepted notification to the console.
- Returns HTTP 202 Accepted.

The service intentionally does not store notifications in PostgreSQL. Logging to the console is sufficient for the coursework requirement and allows messages to be inspected with `docker compose logs`.

## Technologies
- Java 27
- Spring Boot 4.2.0
- Spring MVC
- Maven

## Open in IntelliJ IDEA
1. Choose **File → Open**.
2. Select the `notification-service` folder containing `pom.xml`.
3. Make sure Project SDK is JDK 27.
4. Reload Maven dependencies.

## Run
Open the Maven tool window → Plugins → Spring Boot → double-click `spring-boot:run`.

The service uses port 8083 by default.

## Check
- Health: `GET http://localhost:8083/api/notifications/health`
- Send a test notification: see `../requests/notifications.http`.

When run locally, messages appear in the IntelliJ Run console. When run in Docker, use:

```bash
docker compose logs -f notification-service
```
