# Evidence collection - Ubuntu WSL2 implementation

Run on your VM, not the development container. Save real outputs using `command 2>&1 | tee evidence/NAME.txt` and screenshots using your host screenshot tool. Do not capture passwords, private keys or tokens. Review output before publishing.

- 01: OS version, hostname, users/groups, SSH effective configuration, password aging, UFW status and successful key login.
- 02: nginx configuration test, localhost and remote curl, browser screenshot, access/error logs.
- 03: exporter metrics and service state, Prometheus targets/alerts and Grafana dashboard if installed.
- 04: outage investigation and recovery outputs; write problem, investigation, root cause and resolution with actual observations.
- 05: healthcheck output.
- 06: Docker build, ps, curl, logs and restart policy.

No VM command outputs or screenshots have been fabricated. Local script checks are recorded separately.
