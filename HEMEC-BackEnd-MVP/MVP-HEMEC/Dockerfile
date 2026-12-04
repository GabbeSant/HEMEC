FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
RUN sed -i 's/\r$//' mvnw && sh mvnw -B verify

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/target/MVP-HEMEC-*.jar hemec.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/hemec.jar"]
