# ---------- Stage 1: build the WAR with Maven ----------
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
COPY web ./web
RUN mvn -B -q package -DskipTests

# ---------- Stage 2: run it on Payara Micro (Java EE 8, GlassFish-compatible) ----------
FROM payara/micro:7.2026.12-jdk25

# MySQL JDBC driver (GlassFish used to provide this from its lib folder)
ADD --chown=payara:payara \
    https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar \
    /opt/payara/libs/mysql-connector-j.jar

COPY --from=build --chown=payara:payara /app/target/ROOT.war /opt/payara/deployments/ROOT.war
COPY --chown=payara:payara deploy/start.sh /opt/payara/start.sh

# Render sends traffic to $PORT (we default it to 8080)
ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["sh", "/opt/payara/start.sh"]
