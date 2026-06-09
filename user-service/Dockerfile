# 1. Stage: Use an official, lightweight Java 21 image
# We use 'slim' for a smaller final image size.
# 1. Using the same base images
FROM eclipse-temurin:21.0.2_13-jdk

# 2. Set the working directory inside the container
# This ensures all subsequent commands (COPY, ENTRYPOINT) happen here
WORKDIR /app

# 3. Copy the JAR file
# We copy it directly into the current directory (.) and rename it
COPY target/identity-service.jar user-service.jar

# 4. Expose the port (matches your EXPOSE 9091)
EXPOSE 9091

# 5. Entry point
# Now that we are in /app, "user-service.jar" is found correctly
ENTRYPOINT ["java", "-jar", "user-service.jar"]
