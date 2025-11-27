
# 1. BASE IMAGE: Using a stable, small, official JRE image (Eclipse Temurin)
FROM eclipse-temurin:17-jre-alpine

# 2. APPLICATION ARGS: Define the EXACT path and filename of the JAR.
# Path is relative to the current directory where the 'docker build' command is run.
ARG JAR_FILE=target/ats_checker-0.0.1-SNAPSHOT.jar

# 3. COPY ARTIFACT: Copy the built JAR file into the container
COPY ${JAR_FILE} app.jar

# 4. EXPOSE PORT: Inform Docker that the container listens on the Spring Boot default port
EXPOSE 8080

# 5. ENTRYPOINT: Command to run the JAR file when the container starts
ENTRYPOINT ["java", "-jar", "/app.jar"]