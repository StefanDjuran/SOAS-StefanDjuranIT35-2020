FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/bank-account.jar app.jar
EXPOSE 8200
ENTRYPOINT ["java", "-jar", "app.jar"]
