FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /cliniccare

COPY pom.xml .

RUN mvn dependency:resolve

COPY src ./src

RUN mvn package #-DskipTests

FROM eclipse-temurin:17

WORKDIR /cliniccare

COPY --from=build /cliniccare/target/cliniccare-0.0.1-SNAPSHOT.jar .

ENTRYPOINT ["java", "-jar", "cliniccare-0.0.1-SNAPSHOT.jar"]

EXPOSE 8080