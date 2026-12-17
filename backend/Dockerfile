# ==============================================================================
# DSA Analyzer Backend - Multi-stage Production Dockerfile
# ==============================================================================

# Stage 1: Build the Spring Boot application using Maven and Temurin JDK 17
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Cache Maven dependencies by copying pom.xml first
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build production jar (skip tests during container build; tests run in CI)
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Minimal, secure runtime image
FROM eclipse-temurin:17-jre-alpine AS runner

WORKDIR /app

# Install curl for container health checks
RUN apk add --no-cache curl

# Create non-root system user and group for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy built artifact from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Set ownership to non-root user
RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8080

# Production JVM flags: container memory awareness, G1GC, dev/urandom entropy
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
