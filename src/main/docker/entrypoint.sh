#!/usr/bin/env bash
set -euo pipefail

JBOSS_HOME="${JBOSS_HOME:-/opt/jboss/wildfly}"
CONFIG="${JBOSS_HOME}/standalone/configuration/standalone.xml"
CLI_FILE="/tmp/datasource.cli"

# Variáveis obrigatórias; falha cedo em vez de subir sem banco.
: "${DB_HOST:?DB_HOST não definido}"
: "${DB_PORT:?DB_PORT não definido}"
: "${DB_NAME:?DB_NAME não definido}"
: "${DB_USER:?DB_USER não definido}"
: "${DB_PASSWORD:?DB_PASSWORD não definido}"

# Em restart do mesmo container o datasource já está configurado.
if ! grep -q "CrudDemoDS" "${CONFIG}"; then
    echo "Configurando datasource CrudDemoDS em ${DB_HOST}:${DB_PORT}/${DB_NAME}..."

    cat > "${CLI_FILE}" <<EOF
embed-server --std-out=echo --server-config=standalone.xml
/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql, driver-module-name=org.postgresql, driver-class-name=org.postgresql.Driver)
/subsystem=datasources/data-source=CrudDemoDS:add(jndi-name=java:jboss/datasources/CrudDemoDS, driver-name=postgresql, connection-url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}, user-name=${DB_USER}, password=${DB_PASSWORD}, min-pool-size=2, max-pool-size=20, validate-on-match=true, background-validation=false)
stop-embedded-server
EOF

    "${JBOSS_HOME}/bin/jboss-cli.sh" --file="${CLI_FILE}"
    rm -f "${CLI_FILE}"
else
    echo "Datasource CrudDemoDS já configurado; reutilizando."
fi

# O standalone.sh é o processo principal do container.
exec "${JBOSS_HOME}/bin/standalone.sh" -b 0.0.0.0 -bmanagement 0.0.0.0
