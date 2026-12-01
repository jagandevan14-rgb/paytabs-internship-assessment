# Grafana panel queries

Use Prometheus data source. Create one panel per query; percentages use 0–100 units.

| Panel | PromQL |
|---|---|
| CPU usage % | `100 * (1 - avg(rate(node_cpu_seconds_total{mode="idle"}[5m])))` |
| Memory usage % | `100 * (1 - node_memory_MemAvailable_bytes / node_memory_MemTotal_bytes)` |
| Root disk usage % | `100 * (1 - node_filesystem_free_bytes{mountpoint="/"} / node_filesystem_size_bytes{mountpoint="/"})` |
| Root available bytes | `node_filesystem_avail_bytes{mountpoint="/"}` |
| Network receive bytes/s | `rate(node_network_receive_bytes_total{device!="lo"}[5m])` |
| Network transmit bytes/s | `rate(node_network_transmit_bytes_total{device!="lo"}[5m])` |
| Uptime seconds | `time() - node_boot_time_seconds` |
| Service status | `node_systemd_unit_state{state="active",name=~"nginx.service\u007cssh.service\u007crsyslog.service"}` |

Service value 1 means active, 0 means inactive; missing series requires investigation. Check Prometheus Targets and Alerts pages. Capture real dashboard screenshots after deployment.
