FROM maven:3.10-eclipse-temurin-25 AS build

WORKDIR /workspace

COPY . .

ARG SERVICE

RUN mvn -B -pl "${SERVICE}" -am package -Dmaven.test.skip=true \
    && cp "${SERVICE}/target/${SERVICE}-1.0-SNAPSHOT.jar" /app.jar

FROM eclipse-temurin:25-jre-noble

WORKDIR /app

COPY --from=build /app.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]