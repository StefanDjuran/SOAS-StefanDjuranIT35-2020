FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/crypto-exchange.jar app.jar
EXPOSE 8400
ENTRYPOINT ["java", "-jar", "app.jar"]
