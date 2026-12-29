FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/naming-server.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
