FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY senpai-common/pom.xml /common/pom.xml
COPY senpai-common/src /common/src
WORKDIR /common
RUN mvn clean install -DskipTests

WORKDIR /app
COPY senpai-main/senpai-main/pom.xml .
RUN mvn dependency:go-offline -B

COPY senpai-main/senpai-main/src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

RUN mkdir -p /app/uploads

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

