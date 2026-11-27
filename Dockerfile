# Stage 1: Build the application using JDK 25
FROM eclipse-temurin:25-jdk AS builder

WORKDIR /app

# Copy Gradle wrapper and configuration files first to leverage Docker layer caching
COPY gradlew gradlew.bat ./
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts gradle.properties ./

RUN chmod +x ./gradlew

# Pre-fetch Gradle dependencies
RUN ./gradlew --no-daemon dependencies || true

# Copy source code
COPY src ./src

# Build distribution as-is
RUN ./gradlew --no-daemon installDist

# Stage 2: Runtime image using JRE 25
FROM eclipse-temurin:25-jre

LABEL org.opencontainers.image.source="https://github.com/17thshard/WoBBot"

WORKDIR /app

# Create a non-root user for security
RUN groupadd -g 10001 wobbot && \
    useradd -u 10001 -g wobbot -m -s /bin/false wobbot

# Copy built distribution from builder
COPY --from=builder --chown=wobbot:wobbot /app/build/install/WoBBot /app

USER wobbot:wobbot

ENTRYPOINT ["/app/bin/WoBBot"]
