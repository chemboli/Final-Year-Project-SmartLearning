# Stage 1: Build the application
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy dependency files first (better caching)
COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Stage 2: Run the application (lightweight)
FROM eclipse-temurin:17-jdk

WORKDIR /app

# Copy generated jar
COPY --from=build /app/target/*.jar app.jar

# Match Spring Boot port
EXPOSE 8000

# Run app
ENTRYPOINT ["java", "-jar", "app.jar"]