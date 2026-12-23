
# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY . .

RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build --chown=10001:0 /app/target/*.war /app/app.war

USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.war"]
