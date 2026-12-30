FROM maven:3.9-eclipse-temurin-21 AS montagem
WORKDIR /vigia
COPY pom.xml .
COPY src src
# Os testes precisam de um banco e ja rodam no GitHub
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre
RUN command -v curl >/dev/null || (apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*)
RUN useradd --system vigia
USER vigia
COPY --from=montagem /vigia/target/vigia-api.jar /vigia-api.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/vigia-api.jar"]
