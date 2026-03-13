# ==========================================
# BUILD STAGE
# ==========================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package


# ==========================================
# RUNTIME STAGE
# ==========================================
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/*.jar /app/app.jar

ENV PORT=8086 \
    DB_HOST=websocket-db \
    DB_PORT=5432 \
    DB_NAME=websocket_database \
    DB_USER=postgres \
    DB_PASSWORD=root \
    SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

EXPOSE 8086

ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -Dserver.port=${PORT} -jar app.jar"]
