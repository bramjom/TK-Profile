FROM eclipse-temurin:21-jre
WORKDIR /app
ENV ACTIVE=prod
COPY app.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]