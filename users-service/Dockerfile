FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/users-service.jar app.jar
EXPOSE 8770
ENTRYPOINT ["java", "-jar", "app.jar"]
