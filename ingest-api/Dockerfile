FROM gradle:8.11.1-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle ./gradle
COPY common ./common
COPY ingest-api ./ingest-api
COPY read-api ./read-api
COPY flink-processor ./flink-processor
RUN gradle :ingest-api:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/ingest-api/build/libs/ingest-api.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
