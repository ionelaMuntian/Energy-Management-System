# ---- build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy and cache dependencies
COPY pom.xml .

# Build the app
COPY src ./src
RUN mvn -q -DskipTests package

# ---- runtime stage ----
FROM eclipse-temurin:17-jre
WORKDIR /app

# Install curl for Docker healthcheck
USER root
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Create dedicated group & user (non-root)
RUN groupadd -r spring \
 && useradd -r -g spring -u 1001 -d /home/spring -s /usr/sbin/nologin spring \
 && mkdir -p /home/spring

# Copy jar with correct ownership
COPY --from=build --chown=spring:spring /app/target/*.jar /app/app.jar

USER spring

# Defaults (compose can override)
ENV PORT=8082 \
    SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

EXPOSE 8082

ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -Dserver.port=${PORT} -jar app.jar"]
