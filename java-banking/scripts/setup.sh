#!/usr/bin/env bash

set -eo pipefail
umask 077

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CONFIG="$HOME/.config/novaledger"
SECRETS="$CONFIG/secrets.env"

echo "======================================"
echo "       NOVALEDGER PROJECT SETUP"
echo "======================================"

export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
export PATH="$JAVA_HOME/bin:$PATH"

if [ -f "$HOME/.nvm/nvm.sh" ]; then
    source "$HOME/.nvm/nvm.sh"
    nvm use 22
fi

echo "[1/6] Checking prerequisites..."

for cmd in java mvn node npm openssl curl ss setsid; do
    if ! command -v "$cmd" >/dev/null 2>&1; then
        echo "Missing prerequisite: $cmd"
        exit 1
    fi
done

if ! java -version 2>&1 | grep -q 'version "21'; then
    echo "Java 21 is required."
    exit 1
fi

if ! node -v | grep -q '^v22\.'; then
    echo "Node.js 22 is required."
    exit 1
fi

for port in 9092 9091 5173; do
    if ss -ltnH "sport = :$port" | grep -q .; then
        echo "Port $port is occupied."
        echo "Stop existing services before setup."
        exit 1
    fi
done

echo "Prerequisites verified."

echo "[2/6] Preparing security configuration..."

mkdir -p "$CONFIG"
chmod 700 "$CONFIG"

if [ ! -f "$SECRETS" ]; then
    printf 'export BANK_CARD_SECRET=%s\nexport BANK_INTERNAL_KEY=%s\n' \
        "$(openssl rand -hex 32)" \
        "$(openssl rand -hex 32)" \
        > "$SECRETS"
fi

chmod 600 "$SECRETS"

source "$SECRETS"

if [ "${#BANK_CARD_SECRET}" -lt 32 ] ||
   [ "${#BANK_INTERNAL_KEY}" -lt 32 ]; then
    echo "Invalid existing security keys."
    exit 1
fi

echo "[3/6] Building Core Banking..."

cd "$ROOT/core-banking-service"
mvn clean package

echo "[4/6] Building Gateway..."

cd "$ROOT/gateway-service"
mvn clean package

echo "[5/6] Configuring administrator..."

if ! [[ "${BANK_ADMIN_PASSWORD_HASH:-}" =~ ^\$2[aby]\$12\$[./A-Za-z0-9]{53}$ ]]; then

    mvn -q dependency:build-classpath \
        -Dmdep.outputFile=target/classpath.txt

    ADMIN_PASSWORD=$(openssl rand -hex 16)

    ADMIN_HASH=$(printf '%s\n' "$ADMIN_PASSWORD" |
        java -cp "$(cat target/classpath.txt)" \
        scripts/GeneratePasswordHash.java)

    if ! [[ "$ADMIN_HASH" =~ ^\$2[aby]\$12\$[./A-Za-z0-9]{53}$ ]]; then
        echo "Administrator hash generation failed."
        exit 1
    fi

    sed -i '/^export BANK_ADMIN_PASSWORD_HASH=/d' "$SECRETS"

    printf "export BANK_ADMIN_PASSWORD_HASH='%s'\n" \
        "$ADMIN_HASH" >> "$SECRETS"

    echo "Administrator username: admin"
    printf 'Administrator password: %s\n' "$ADMIN_PASSWORD"
    echo "Save this password privately."

    unset ADMIN_PASSWORD ADMIN_HASH
else
    echo "Existing administrator configuration preserved."
fi

echo "[6/6] Installing React frontend..."

cd "$ROOT/frontend"

npm ci
npm run lint
npm run build

echo ""
echo "======================================"
echo "       NOVALEDGER SETUP COMPLETE"
echo "======================================"
echo "Start:  bash scripts/start.sh"
echo "Stop:   bash scripts/stop.sh"
echo "Status: bash scripts/status.sh"
echo "URL:    http://localhost:5173/"
echo "======================================"
