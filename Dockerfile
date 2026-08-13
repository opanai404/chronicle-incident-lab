FROM maven:3.9.13-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY sample-data ./sample-data
COPY src ./src

RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --create-home --shell /usr/sbin/nologin chronicle
COPY --from=build /workspace/target/chronicle-incident-lab-0.1.0-SNAPSHOT.jar /app/app.jar
USER chronicle

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
