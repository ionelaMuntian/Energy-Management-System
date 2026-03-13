# ---- build ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# ---- runtime ----
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd -r -u 1001 spring && mkdir -p /home/spring && chown -R spring:spring /home/spring
COPY --from=build --chown=spring:spring /app/target/*SNAPSHOT.jar /app/app.jar
USER spring

# REMOVE simulator defaults — let docker-compose provide them!
ENV PORT=8090 \
    SPRING_RABBITMQ_HOST=rabbitmq \
    SPRING_RABBITMQ_PORT=5672 \
    SPRING_RABBITMQ_USERNAME=app \
    SPRING_RABBITMQ_PASSWORD=app

EXPOSE 8090
ENTRYPOINT ["sh","-c","exec java -Xms64m -Xmx256m -jar app.jar"]
