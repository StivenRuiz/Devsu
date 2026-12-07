FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --chmod=0644 target/customer-service-0.0.1-SNAPSHOT.jar app.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "app.jar"]
HEALTHCHECK --interval=3s --timeout=2s --start-period=20s --retries=10 \
    CMD ["curl", "-fsS", "http://localhost:8091/actuator/health"]
