# syntax=docker/dockerfile:1
ARG JAVA_VERSION=25
FROM maven:3.9-eclipse-temurin-25 AS build
ARG MODULE
WORKDIR /src
ENV MAVEN_OPTS="-Xmx512m"
COPY ${MODULE}/pom.xml ./pom.xml
COPY ${MODULE}/src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package && cp target/*.jar /tmp/application.jar
FROM eclipse-temurin:${JAVA_VERSION}-jre
ARG MODULE
WORKDIR /app
COPY --from=build /tmp/application.jar ./application.jar
COPY ${MODULE}/src/main/resources/application.properties.example ./application.properties
RUN groupadd --system app && useradd --system --gid app --home-dir /app app
USER app
ENTRYPOINT ["java","-jar","/app/application.jar"]
