FROM maven:3.9.9-eclipse-temurin-24 AS build
WORKDIR /ai-companion
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:24-jre-alpine
WORKDIR /ai-companion
COPY --from=build /ai-companion/target/*.jar ai-companion.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "ai-companion.jar"]