# Step 1: Build stage
FROM eclipse-temurin:17-jdk-focal AS build
WORKDIR /app

# Copy gradle files
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Grant execute permission and fix line endings for gradlew
RUN chmod +x gradlew && sed -i 's/\r$//' gradlew

# Copy source code
COPY src src

# Build the application
RUN ./gradlew clean bootJar -x test

# Step 2: Run stage
FROM eclipse-temurin:17-jre-focal
WORKDIR /app

# Copy the built jar from the build stage
# The bootJar task usually produces a single executable jar in build/libs/
COPY --from=build /app/build/libs/*.jar app.jar

# Expose the port the app runs on
EXPOSE 8089

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
