FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
COPY frontend frontend
RUN mvn -B -Pproduction clean package
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/drivenext-1.0.0-SNAPSHOT.jar app.jar
COPY config config
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
