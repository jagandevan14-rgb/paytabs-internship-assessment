# Architecture

```mermaid
flowchart TD
  U[Browser and SSH client] --> F[UFW: TCP 22, 80, 443]
  F --> N[Nginx host: 80]
  F --> S[SSH: 22]
  subgraph Ubuntu VM
    N --> W[Static website]
    E[Node Exporter: loopback 9100] --> M[Linux and systemd metrics]
    P[Prometheus: loopback 9090] --> E
    G[Grafana: loopback 3000] --> P
    D[Docker Nginx: loopback 8080]
    H[healthcheck.sh] --> M
  end
  S --> G
```
SSH tunnel provides dashboard access; 443 is permitted but no TLS service is deployed. Docker and monitoring listeners are loopback only. Adminuser has sudo; appuser does not. SSH keys are used for remote login.
