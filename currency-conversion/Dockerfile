FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/currency-conversion.jar app.jar
EXPOSE 8100
ENTRYPOINT ["java", "-jar", "app.jar"]
