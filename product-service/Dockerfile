FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/product-service-1.0.0.jar app.jar

EXPOSE 8083

CMD ["java", "-jar", "app.jar"]
