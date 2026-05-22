FROM gradle:8.13-jdk21-alpine AS builder
WORKDIR /app

COPY build.gradle settings.gradle ./
COPY src/ src/
COPY customer-service-mock/ customer-service-mock/

RUN gradle :customer-service-mock:bootJar --no-daemon -x test && \
    find customer-service-mock/build/libs -name "*.jar" ! -name "*-plain.jar" -exec cp {} customer-service-mock/build/libs/app.jar \;

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/customer-service-mock/build/libs/app.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
