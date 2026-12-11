# Build stage
FROM gradle:8.14.9-jdk21 AS build
WORKDIR /workspace

# Copy only build files first for better layer caching
COPY backend/gradle ./gradle
COPY backend/gradlew backend/gradlew.bat backend/build.gradle.kts backend/settings.gradle.kts backend/gradle.properties ./
# Proto is referenced from ../proto in build.gradle.kts
COPY proto /proto

# Pre-download dependencies
RUN chmod +x ./gradlew && ./gradlew --no-daemon dependencies || true

COPY backend/src ./src
RUN ./gradlew --no-daemon bootJar -x test

# Run stage
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar
EXPOSE 8081 9090
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
