FROM gradle:8.13-jdk21-alpine AS builder
WORKDIR /app

COPY build.gradle settings.gradle ./
COPY src/ src/
COPY customer-service-mock/ customer-service-mock/

RUN gradle :bootJar --no-daemon -x test && \
    find build/libs -name "*.jar" ! -name "*-plain.jar" -exec cp {} build/libs/app.jar \;

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/build/libs/app.jar app.jar

VOLUME /app/uploads
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
