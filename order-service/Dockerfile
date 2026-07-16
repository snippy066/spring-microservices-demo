# syntax=docker/dockerfile:1
# Build context is the repository ROOT (see docker-compose.yml).

### Build stage
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY common/ common/
COPY order-service/ order-service/
RUN chmod +x mvnw && ./mvnw -B -pl order-service -am -DskipTests clean package

### Runtime stage
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
RUN addgroup --system app && adduser --system --ingroup app app
COPY --from=build /workspace/order-service/target/*.jar app.jar
USER app
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
