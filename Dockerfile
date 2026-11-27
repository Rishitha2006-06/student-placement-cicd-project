FROM eclipse-temurin:25-jre
WORKDIR /app

# Run container as a secure, unprivileged non-root user
RUN useradd --system --uid 10001 appuser
COPY target/student-placement-0.0.1-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-jar","/app/app.jar"]
