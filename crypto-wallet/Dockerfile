FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/crypto-wallet.jar app.jar
EXPOSE 8300
ENTRYPOINT ["java", "-jar", "app.jar"]
