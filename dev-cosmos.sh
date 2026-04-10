#!/usr/bin/env bash
set -euo pipefail

CONTAINER_NAME="cosmos-emulator"
EMULATOR_URI="https://localhost:8081/"
EMULATOR_KEY="C2y6yDjf5/R+ob0N8A7Cgv30VRDJIWEHLM+4QDU5DE2nQ9nDuVTqobD4b8mGGyPMbIZnqyMsEcaGQy67XIw/Jw=="
EMULATOR_DB="notifier"
TRUSTSTORE="${HOME}/.cosmos-emulator-truststore.jks"
TRUSTSTORE_PASS="changeit"

echo "==> Cosmos DB Emulator"

# If already running, stop and remove it so we can recreate with correct settings
if docker ps --format '{{.Names}}' | grep -q "^${CONTAINER_NAME}$"; then
    echo "    Stopping existing container '${CONTAINER_NAME}'..."
    docker rm -f "${CONTAINER_NAME}" > /dev/null
fi

if true; then
    # Remove a stopped container with the same name if it exists
    if docker ps -a --format '{{.Names}}' | grep -q "^${CONTAINER_NAME}$"; then
        echo "    Removing stopped container '${CONTAINER_NAME}'..."
        docker rm "${CONTAINER_NAME}" > /dev/null
    fi

    echo "    Starting emulator container..."
    docker run -d \
        --name "${CONTAINER_NAME}" \
        --platform linux/amd64 \
        -e AZURE_COSMOS_EMULATOR_IP_ADDRESS_OVERRIDE=127.0.0.1 \
        -p 8081:8081 \
        -p 10251-10254:10251-10254 \
        mcr.microsoft.com/cosmosdb/linux/azure-cosmos-emulator > /dev/null

    echo "    Waiting for emulator to be ready..."
    until curl -sk "${EMULATOR_URI}" > /dev/null 2>&1; do
        printf "."
        sleep 2
    done
    echo " ready."
fi

# --- SSL certificate setup ---
echo "    Setting up emulator SSL certificate..."

EMULATOR_PEM="/tmp/cosmos-emulator.pem"
echo Q | openssl s_client -connect localhost:8081 2>/dev/null \
    | sed -n '/-----BEGIN CERTIFICATE-----/,/-----END CERTIFICATE-----/p' \
    > "${EMULATOR_PEM}"

# Locate the JVM's default cacerts using the java.home property
JAVA_HOME_DETECTED="$(java -XshowSettings:properties -version 2>&1 \
    | grep 'java\.home' | sed 's/.*= *//' | tr -d '[:space:]')"
SRC_CACERTS="${JAVA_HOME_DETECTED}/lib/security/cacerts"

if [ -f "${SRC_CACERTS}" ]; then
    cp "${SRC_CACERTS}" "${TRUSTSTORE}"
    # Remove stale alias if present, then import fresh cert
    keytool -delete -alias cosmos-emulator \
        -keystore "${TRUSTSTORE}" -storepass "${TRUSTSTORE_PASS}" -noprompt 2>/dev/null || true
    keytool -import -noprompt -alias cosmos-emulator \
        -keystore "${TRUSTSTORE}" \
        -storepass "${TRUSTSTORE_PASS}" \
        -file "${EMULATOR_PEM}"
    echo "    Truststore ready at ${TRUSTSTORE}"
else
    echo "    Warning: cacerts not found at ${SRC_CACERTS} — skipping truststore setup."
    echo "    You may see SSL errors; manually add the emulator cert to your Java truststore."
fi

echo ""
echo "    Run the backend with:"
echo ""
echo "    AZURE_COSMOS_URI='${EMULATOR_URI}' \\"
echo "    AZURE_COSMOS_KEY='${EMULATOR_KEY}' \\"
echo "    AZURE_COSMOS_DATABASE='${EMULATOR_DB}' \\"
echo "    ./gradlew :backend:bootRun"
echo ""
