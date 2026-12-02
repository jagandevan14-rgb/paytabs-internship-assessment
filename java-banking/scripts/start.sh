#!/usr/bin/env bash

set -eo pipefail
umask 077

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
STATE="$HOME/.local/state/novaledger"
CONFIG="$HOME/.config/novaledger/secrets.env"

mkdir -p "$STATE/logs"

export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
export PATH="$JAVA_HOME/bin:$PATH"

if [ ! -f "$CONFIG" ]; then
    echo "Security configuration missing."
    exit 1
fi

source "$CONFIG"

if [ "${#BANK_CARD_SECRET}" -lt 32 ] ||
   [ "${#BANK_INTERNAL_KEY}" -lt 32 ]; then
    echo "Invalid security configuration."
    exit 1
fi

if ! [[ "$BANK_ADMIN_PASSWORD_HASH" =~ ^\$2[aby]\$12\$[./A-Za-z0-9]{53}$ ]]; then
    echo "Invalid administrator password hash."
    exit 1
fi

if [ -f "$HOME/.nvm/nvm.sh" ]; then
    source "$HOME/.nvm/nvm.sh"
    nvm use 22 >/dev/null
fi

health() {
    curl -fsS --max-time 3 \
        "http://127.0.0.1:$1/health" 2>/dev/null |
        grep -q '"status":"UP"'
}

wait_for_service() {
    local name="$1"
    local port="$2"

    echo "Waiting for $name..."

    for ((i=1; i<=90; i++)); do
        if health "$port"; then
            echo "$name is UP."
            return 0
        fi
        sleep 3
    done

    echo "$name failed to become ready."
    echo "Check logs in $STATE/logs"
    return 1
}

start_service() {
    local name="$1"
    local port="$2"
    local directory="$3"
    shift 3

    if health "$port"; then
        echo "$name is already running."
        return 0
    fi

    if ss -ltnH "sport = :$port" | grep -q .; then
        echo "Port $port is occupied. Cannot start $name."
        return 1
    fi

    echo "Starting $name..."

    (
        cd "$directory"
        exec nohup setsid "$@"
    ) > "$STATE/logs/$name.log" 2>&1 < /dev/null &

    pid=$!
    echo "$pid" > "$STATE/$name.pid"
    awk '{print $22}' "/proc/$pid/stat" > "$STATE/$name.starttime"

    wait_for_service "$name" "$port"
}

echo "======================================"
echo "        NOVALEDGER BANKING"
echo "======================================"

start_service \
    core 9092 "$ROOT/core-banking-service" \
    java -Xms128m -Xmx384m \
    -jar target/core-banking-service-1.0.0.jar

start_service \
    gateway 9091 "$ROOT/gateway-service" \
    java -Xms64m -Xmx256m \
    -jar target/gateway-service-1.0.0.jar

start_service \
    frontend 5173 "$ROOT/frontend" \
    npm run dev

echo ""
echo "======================================"
echo " All NovaLedger services are UP"
echo "======================================"
echo " Core Banking : 9092"
echo " Gateway      : 9091"
echo " Frontend     : 5173"
echo " Browser      : http://localhost:5173/"
echo "======================================"

if command -v explorer.exe >/dev/null 2>&1; then
    explorer.exe "http://localhost:5173/" \
        >/dev/null 2>&1 || true
elif command -v xdg-open >/dev/null 2>&1; then
    xdg-open "http://localhost:5173/" \
        >/dev/null 2>&1 || true
fi
