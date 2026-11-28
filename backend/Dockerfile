# ---------- Stage 1: build the jar with Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Download dependencies first (this layer is cached as long as pom.xml doesn't change)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Build the app. Tests are skipped: the default test starts the whole app and needs the real database
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Stage 2: small image that only runs the jar ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081

# DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET come from docker-compose (backend/.env)
ENTRYPOINT ["java", "-jar", "app.jar"]
