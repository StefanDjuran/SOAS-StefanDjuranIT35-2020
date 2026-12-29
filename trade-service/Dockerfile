FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/trade-service.jar app.jar
EXPOSE 8600
ENTRYPOINT ["java", "-jar", "app.jar"]
