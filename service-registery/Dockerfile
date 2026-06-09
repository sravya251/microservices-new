FROM eclipse-temurin:21.0.2_13-jdk

WORKDIR /app

COPY target/*.jar service-registry.jar

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "service-registry.jar"]
