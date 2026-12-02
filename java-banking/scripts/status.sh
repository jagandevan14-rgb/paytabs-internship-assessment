#!/usr/bin/env bash

STATE="$HOME/.local/state/novaledger"

check_service() {
    local name="$1"
    local port="$2"

    if curl -fsS --max-time 5 \
        "http://127.0.0.1:$port/health" 2>/dev/null |
        grep -q '"status":"UP"'; then

        printf "%-20s %-8s UP\n" "$name" "$port"
    else
        printf "%-20s %-8s DOWN\n" "$name" "$port"
    fi
}

echo "========================================"
echo "       NOVALEDGER SERVICE STATUS"
echo "========================================"

printf "%-20s %-8s %s\n" "SERVICE" "PORT" "STATUS"

check_service "Core Banking" 9092
check_service "Gateway" 9091
check_service "Frontend" 5173

echo "========================================"
echo "Runtime logs: $STATE/logs"
echo "Browser: http://localhost:5173/"
