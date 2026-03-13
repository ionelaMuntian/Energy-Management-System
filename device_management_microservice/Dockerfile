# ==========================================
#  BUILD STAGE
# ==========================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

# Copy source & build
COPY src ./src
RUN mvn -q -DskipTests package


# ==========================================
#  RUNTIME STAGE
# ==========================================
FROM eclipse-temurin:17-jre
WORKDIR /app

# Create non-root user
RUN groupadd -r spring \
 && useradd -r -g spring -u 1001 -d /home/spring -s /usr/sbin/nologin spring \
 && mkdir -p /home/spring

# Copy JAR
COPY --from=build --chown=spring:spring /app/target/*.jar /app/app.jar

USER spring

ENV PORT=8080 \
    EXTERNAL_USER_SERVICE_BASE_URL=http://user-service:8080 \
    EXTERNAL_INTERNAL_TOKEN=super-secret \
    SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

EXPOSE 8080

ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS \
  -Dserver.port=${PORT} \
  -Dexternal.userServiceBaseUrl=${EXTERNAL_USER_SERVICE_BASE_URL} \
  -Dexternal.internalToken=${EXTERNAL_INTERNAL_TOKEN} \
  -jar app.jar"]
