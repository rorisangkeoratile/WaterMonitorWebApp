#!/bin/sh
# Starts Payara Micro and creates the jdbc/smartjojo data source
# (the one persistence.xml expects) from environment variables.
#
# Required: DB_HOST, DB_NAME, DB_USER, DB_PASSWORD
# Optional: DB_PORT (3306), DB_SSL_MODE (REQUIRED), DB_TIMEZONE (Africa/Johannesburg),
#           DB_SESSION_TIME_ZONE (+02:00)
set -e

for v in DB_HOST DB_NAME DB_USER DB_PASSWORD; do
    eval "val=\${$v}"
    if [ -z "$val" ]; then
        echo "ERROR: environment variable $v is not set." >&2
        exit 1
    fi
done

# asadmin property values must escape backslash, colon and equals
esc() { printf '%s' "$1" | sed -e 's/\\/\\\\/g' -e 's/:/\\:/g' -e 's/=/\\=/g'; }

PROPS="serverName=$(esc "$DB_HOST")"
PROPS="$PROPS:portNumber=$(esc "${DB_PORT:-3306}")"
PROPS="$PROPS:databaseName=$(esc "$DB_NAME")"
PROPS="$PROPS:user=$(esc "$DB_USER")"
PROPS="$PROPS:password=$(esc "$DB_PASSWORD")"
PROPS="$PROPS:sslMode=$(esc "${DB_SSL_MODE:-REQUIRED}")"
PROPS="$PROPS:serverTimezone=$(esc "${DB_TIMEZONE:-Africa/Johannesburg}")"
PROPS="$PROPS:allowPublicKeyRetrieval=true"
# Hosted MySQL runs in UTC; make NOW() in the stored procedure match the app (SAST)
#   (quotes are escaped so the boot-command parser keeps them)
PROPS="$PROPS:sessionVariables=time_zone\\='$(esc "${DB_SESSION_TIME_ZONE:-+02:00}")'"
PROPS=$(printf '%s' "$PROPS" | sed "s/'/\\\\'/g")
# Payara sets its own JVM-wide keystore; without these the MySQL driver offers
# Payara's certificate during the TLS handshake and the server drops the link.
PROPS="$PROPS:fallbackToSystemKeyStore=false:fallbackToSystemTrustStore=false"

POSTBOOT=/tmp/post-boot-commands.asadmin
cat > "$POSTBOOT" <<EOF
create-jdbc-connection-pool --datasourceclassname=com.mysql.cj.jdbc.MysqlDataSource --restype=javax.sql.DataSource --steadypoolsize=1 --maxpoolsize=5 --isconnectvalidatereq=true --validationmethod=meta-data --failconnection=true --property $PROPS smartjojoPool
create-jdbc-resource --connectionpoolid=smartjojoPool jdbc/smartjojo
EOF
chmod 600 "$POSTBOOT"

exec java \
    -XX:+UseContainerSupport -XX:MaxRAMPercentage=40.0 -XX:+UseSerialGC -Xss512k \
    -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=64m -XX:MaxDirectMemorySize=32m -XX:TieredStopAtLevel=1 \
    -Duser.timezone="${DB_TIMEZONE:-Africa/Johannesburg}" \
    -jar /opt/payara/payara-micro.jar \
    --port "${PORT:-8080}" \
    --nocluster \
    --addLibs /opt/payara/libs/mysql-connector-j.jar \
    --postbootcommandfile "$POSTBOOT" \
    --deploy /opt/payara/deployments/ROOT.war \
    --contextroot /
