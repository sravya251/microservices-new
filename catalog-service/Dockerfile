# 1. Stage: Use an official, lightweight Java 21 image
# We use 'slim' for a smaller final image size.
FROM eclipse-temurin:21.0.2_13-jdk

# 2. Set the working directory inside the container
# This ensures all subsequent commands (COPY, ENTRYPOINT) happen here
WORKDIR /app

# 3. Copy the packaged JAR file into the container
# This assumes you have already run 'mvn package' or 'mvn install'
COPY target/catalogs-service.jar catalogs-service.jar

# 4. Expose the port the application runs on
# This is usually the server.port defined in your application.properties (8081)
EXPOSE 9092

# 5. Define the entry point to run the Spring Boot application
# 'java -jar app.jar' starts the executable Spring Boot JAR
ENTRYPOINT ["java", "-jar", "catalogs-service.jar"]