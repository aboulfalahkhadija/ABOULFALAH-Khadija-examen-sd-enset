FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace
COPY pom.xml .
COPY config-service/pom.xml config-service/
COPY discovery-service/pom.xml discovery-service/
COPY gateway-service/pom.xml gateway-service/
COPY beneficiaire-service/pom.xml beneficiaire-service/
COPY virement-service/pom.xml virement-service/
COPY chat-bot-service/pom.xml chat-bot-service/
COPY beneficiaire-service/src beneficiaire-service/src
RUN mvn -pl beneficiaire-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY --from=builder /workspace/beneficiaire-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
