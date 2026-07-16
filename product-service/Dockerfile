# syntax=docker/dockerfile:1
# Build context is the repository ROOT (see docker-compose.yml).

### Build stage
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY common/ common/
COPY product-service/ product-service/
RUN chmod +x mvnw && ./mvnw -B -pl product-service -am -DskipTests clean package

### Runtime stage
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
RUN addgroup --system app && adduser --system --ingroup app app
COPY --from=build /workspace/product-service/target/*.jar app.jar
USER app
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
