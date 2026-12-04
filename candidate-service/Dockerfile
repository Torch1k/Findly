# Stage 1: compile the application using Maven and JDK 27.
FROM maven:3.10.2-eclipse-temurin-27 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: run the application using a smaller Java runtime image.
FROM eclipse-temurin:27-jre-resolute
WORKDIR /app
COPY --from=build /app/target/candidate-service-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
