#!/usr/bin/env bash
set -euo pipefail
cpu() { awk '/^cpu / {print $2+$3+$4+$5+$6+$7+$8+$9, $5+$6; exit}' /proc/stat; }
read -r t1 i1 < <(cpu)
sleep 1
read -r t2 i2 < <(cpu)
printf 'Server Health Report\n----------------------\nHostname : %s\nUptime : %s\n' "$(hostname)" "$(uptime -p)"
awk -v t="$((t2-t1))" -v i="$((i2-i1))" 'BEGIN {printf "CPU Usage : %.1f%%\n", (t>0?100*(t-i)/t:0)}'
awk '/^MemTotal:/ {t=$2} /^MemAvailable:/ {a=$2} END {printf "Memory Usage : %.1f%%\n",100*(t-a)/t}' /proc/meminfo
printf 'Disk Usage : %s\n' "$(df -P / | awk 'NR==2 {print $5}')"
printf '\nServices\nNginx : '
if systemctl is-active --quiet nginx 2>/dev/null; then echo Running; else echo 'Not active or systemd unavailable'; fi
printf '\nTop 5 Memory Consuming Processes\n'
ps -eo pid,comm,%mem,rss --sort=-rss | sed -n '1,6p'
