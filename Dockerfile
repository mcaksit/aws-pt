FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /workspace

# Resolve stable dependencies before copying source so normal code changes reuse this layer.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw --batch-mode -q -DskipTests dependency:go-offline

COPY src/ src/
RUN ./mvnw --batch-mode -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine

# The service does not need operating-system root privileges at runtime.
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /workspace/target/aws-personal-training-*.jar application.jar

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/application.jar"]
