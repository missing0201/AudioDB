# Builds every service in one Maven run, then makes one small image per service (MODULE).
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
ARG MODULE
WORKDIR /app
RUN useradd --system app && mkdir -p /data/uploads && chown -R app /data
COPY --from=build /app/${MODULE}/target/*.jar app.jar
USER app
ENTRYPOINT ["java", "-jar", "app.jar"]
