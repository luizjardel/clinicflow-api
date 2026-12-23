
# Etapa 1: compilação
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY clinicflow-api/pom.xml .
COPY clinicflow-api/src ./src

RUN mvn clean package -DskipTests

# Etapa 2: execução
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
