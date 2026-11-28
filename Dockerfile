# syntax=docker/dockerfile:1

# ---------- Build ----------
FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src
RUN mvn -B -Dmaven.test.skip=true package

# ---------- Runtime ----------
FROM quay.io/wildfly/wildfly:36.0.1.Final-jdk21

ARG POSTGRESQL_JDBC_VERSION=42.7.15

USER root

# Driver PostgreSQL como módulo JBoss, sem colocar o driver no WAR.
RUN mkdir -p /opt/jboss/wildfly/modules/org/postgresql/main \
    && curl -fsSL -o /opt/jboss/wildfly/modules/org/postgresql/main/postgresql.jar \
       "https://repo1.maven.org/maven2/org/postgresql/postgresql/${POSTGRESQL_JDBC_VERSION}/postgresql-${POSTGRESQL_JDBC_VERSION}.jar"

COPY src/main/docker/postgresql-module.xml \
     /opt/jboss/wildfly/modules/org/postgresql/main/module.xml

# Aplicação publicada como ROOT para responder em "/".
COPY --from=build /build/target/jsf-primefaces-jakarta.war \
     /opt/jboss/wildfly/standalone/deployments/ROOT.war

COPY src/main/docker/entrypoint.sh /opt/jboss/entrypoint.sh

RUN chmod +x /opt/jboss/entrypoint.sh \
    && chown -R jboss:jboss /opt/jboss/wildfly/modules/org/postgresql \
       /opt/jboss/wildfly/standalone/deployments /opt/jboss/entrypoint.sh

USER jboss

EXPOSE 8080 9990

HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=20 \
    CMD /opt/jboss/wildfly/bin/jboss-cli.sh --connect \
        --command=":read-attribute(name=server-state)" | grep -q running || exit 1

ENTRYPOINT ["/opt/jboss/entrypoint.sh"]
