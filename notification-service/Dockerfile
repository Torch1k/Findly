# Stage 1: compile the application using Maven and JDK 27.
FROM maven:3.10.2-eclipse-temurin-27 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

# Stage 2: run the application using a smaller Java runtime image.
FROM eclipse-temurin:27-jre-ubi10-minimal
WORKDIR /app
COPY --from=build /app/target/notification-service-0.1.0-SNAPSHOT.jar app.jar

# Run as a non-root user inside the container.
USER 10001

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
