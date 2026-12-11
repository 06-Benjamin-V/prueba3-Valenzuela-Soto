FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV APP_ENV=production
RUN groupadd --system app && useradd --system --gid app --home-dir /app app
COPY --from=build /workspace/target/rickmorty-api-0.0.1-SNAPSHOT.jar /app/app.jar
USER app
EXPOSE 3001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
