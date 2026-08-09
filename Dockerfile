# Stage 1: Build the application and extract layers
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /build

ARG SERVICE_NAME

# Copy the rest of the project and build
COPY . .
# Install bash for Maven 3.9+ compatibility and make wrapper executable
RUN apk add --no-cache bash && chmod +x ./mvnw

RUN --mount=type=cache,target=/root/.m2 ./mvnw clean package -pl ${SERVICE_NAME} -am -DskipTests

# Extract layers using Spring Boot's layertools
WORKDIR /build/${SERVICE_NAME}/target
RUN java -Djarmode=layertools -jar ${SERVICE_NAME}-*.jar extract

# Stage 2: Create the minimal runtime image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
ARG SERVICE_NAME

# Create a non-root user for better security
RUN addgroup -S spring && adduser -S spring -G spring

# Copy extracted layers with correct ownership
COPY --chown=spring:spring --from=builder /build/${SERVICE_NAME}/target/dependencies/ ./
COPY --chown=spring:spring --from=builder /build/${SERVICE_NAME}/target/spring-boot-loader/ ./
COPY --chown=spring:spring --from=builder /build/${SERVICE_NAME}/target/snapshot-dependencies/ ./
COPY --chown=spring:spring --from=builder /build/${SERVICE_NAME}/target/application/ ./

USER spring:spring

# Expose standard port
EXPOSE 8080

# Launch the app using JarLauncher
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
