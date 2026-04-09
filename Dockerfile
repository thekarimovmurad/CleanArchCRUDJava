# ----- Stage 1: Build -----
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# Copy pom.xml first for dependency caching.
COPY pom.xml .

# Pre-download dependencies. Retries on flaky network and skips
# checking for newer SNAPSHOTs to avoid extra round trips.
# || true means: don't fail the build here — the next mvn package
# step will retry anything that didn't download.
RUN mvn dependency:go-offline -B \
    -Dmaven.wagon.http.retryHandler.count=3 \
    -Dmaven.wagon.httpconnectionManager.ttlSeconds=60 \
    || true

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests -B \
    -Dmaven.wagon.http.retryHandler.count=3

# ----- Stage 2: Runtime -----
FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app

COPY --from=builder /build/target/*.jar app.jar

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]