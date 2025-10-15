# Use Java 17 runtime (match your Spring Boot target)
FROM eclipse-temurin:17-jdk-jammy

ARG JAR_FILE=target/*.jar
WORKDIR /app
COPY ${JAR_FILE} app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar","--server.port=8081"]
