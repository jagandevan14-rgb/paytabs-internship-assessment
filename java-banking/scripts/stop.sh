#!/usr/bin/env bash

set -u

STATE="$HOME/.local/state/novaledger"

stop_service() {
    local name="$1"
    local pidfile="$STATE/$name.pid"
    local timefile="$STATE/$name.starttime"

    if [ ! -f "$pidfile" ] ||
       [ ! -f "$timefile" ]; then
        echo "$name: No tracked process."
        return
    fi

    local pid
    local saved_time
    local current_time
    local pgid

    pid=$(cat "$pidfile")
    saved_time=$(cat "$timefile")

    if ! [[ "$pid" =~ ^[1-9][0-9]*$ ]] ||
       [ "$pid" -le 1 ]; then
        echo "$name: Invalid PID. Skipping."
        return
    fi

    if [ ! -r "/proc/$pid/stat" ]; then
        echo "$name: Already stopped."
        rm -f "$pidfile" "$timefile"
        return
    fi

    current_time=$(awk '{print $22}' "/proc/$pid/stat")
    pgid=$(ps -o pgid= -p "$pid" | tr -d ' ')

    if [ "$saved_time" != "$current_time" ] ||
       [ "$pgid" != "$pid" ]; then
        echo "$name: Process identity mismatch. Skipping."
        return
    fi

    echo "Stopping $name..."

    if ! kill -TERM -- "-$pid"; then
        echo "$name: Unable to send shutdown signal."
        return
    fi

    for ((i=1; i<=30; i++)); do
        if ! kill -0 -- "-$pid" 2>/dev/null; then
            rm -f "$pidfile" "$timefile"
            echo "$name stopped."
            return
        fi

        sleep 1
    done

    echo "$name: Shutdown incomplete. Inspect manually."
}

echo "======================================"
echo "       NOVALEDGER SHUTDOWN"
echo "======================================"

stop_service frontend
stop_service gateway
stop_service core

echo "======================================"
echo "Shutdown check completed."
echo "Run bash scripts/status.sh to verify."
