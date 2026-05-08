# Stage 1: Maven builds the JAR
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /build

COPY lambda/pom.xml .
RUN mvn dependency:go-offline

COPY lambda/src ./src
RUN mvn clean package -DskipTests


# Stage 2: AWS Lambda Java runtime
FROM public.ecr.aws/lambda/java:17

COPY --from=builder /build/target/*.jar ${LAMBDA_TASK_ROOT}/lib/

CMD ["com.urlshortener.handler.CreateUrl::handleRequest"]