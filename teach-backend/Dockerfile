FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/demo-springboot-*.jar app.jar

RUN mkdir -p /app/uploads

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]
