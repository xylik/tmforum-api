FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy the JAR file
COPY target/tmforum-poc-demo-*.jar app.jar

# Expose the default port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8080/products/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

# Default environment is in-memory for simplicity
ENV MICRONAUT_ENVIRONMENTS=in-memory