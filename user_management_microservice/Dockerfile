# ---- build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache deps
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

# Build
COPY src ./src
RUN mvn -q -DskipTests package

# ---- runtime stage ----
FROM eclipse-temurin:17-jre
WORKDIR /app

# Create dedicated group & user (Debian-based image)
RUN groupadd -r spring \
 && useradd -r -g spring -u 1001 -d /home/spring -s /usr/sbin/nologin spring \
 && mkdir -p /home/spring

# Copy fat jar and set ownership in one step
COPY --from=build --chown=spring:spring /app/target/*.jar /app/app.jar

USER spring

# Defaults (overridable via docker-compose)
# Maps to:
#  external.deviceServiceBaseUrl  <- EXTERNAL_DEVICE_SERVICE_BASE_URL
#  external.internalToken         <- EXTERNAL_INTERNAL_TOKEN
ENV PORT=8080 \
    EXTERNAL_DEVICE_SERVICE_BASE_URL=http://device-service:8080 \
    EXTERNAL_INTERNAL_TOKEN=super-secret \
    SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

EXPOSE 8080

# Pass external.* explicitly; use exec for proper signal handling
ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -Dserver.port=${PORT} -Dexternal.deviceServiceBaseUrl=${EXTERNAL_DEVICE_SERVICE_BASE_URL} -Dexternal.internalToken=${EXTERNAL_INTERNAL_TOKEN} -jar app.jar"]
