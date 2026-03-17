#FROM eclipse-temurin:25-jdk-alpine AS builder
#LABEL authors="vicky"
#WORKDIR /app
#
#
#ARG GITHUB_ACTOR
#ARG GITHUB_TOKEN
#COPY settings.xml .
#COPY . .
#
#RUN ./mvnw clean package -DskipTests -Dflyway.skip=true -s settings.xml
#
#FROM eclipse-temurin:25-jre-alpine
#WORKDIR /app
#COPY --from=builder /app/target/*.jar caseservice.jar
#EXPOSE 8080
#ENTRYPOINT ["java", "-jar", "caseservice.jar"]