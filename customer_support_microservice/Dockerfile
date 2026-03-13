##############################
# BUILD STAGE
##############################
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and download dependencies before copying source
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

# Copy source code and build
COPY src ./src
RUN mvn -q -DskipTests package


##############################
# RUNTIME STAGE
##############################
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose service port
EXPOSE 8087

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]