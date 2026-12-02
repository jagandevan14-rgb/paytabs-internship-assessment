# Architecture

```mermaid
flowchart TD
  U[Browser and SSH client] --> F[UFW: TCP 22, 80, 443]
  F --> N[Nginx host: 80]
  F --> S[SSH: 22]
  subgraph Ubuntu WSL2
    N --> W[Static website]
    E[Node Exporter: loopback 9100] --> M[Linux and systemd metrics]
    P[Prometheus: loopback 9090] --> E
    G[Grafana: loopback 3000] --> P
    D[Docker Nginx: loopback 8080]
    H[healthcheck.sh] --> M
  end
  S --> G
```
SSH tunneling is the intended method for dashboard access; 443 is permitted but no TLS service is deployed. Docker and monitoring listeners are loopback only. Adminuser has sudo; appuser does not. SSH key authentication was verified locally.

## Implementation Environment

- Hostname: server01
- Operating system: Ubuntu 26.04.1 LTS
- Platform: WSL2
- All monitoring and Docker ports verified as loopback-only.
- Local SSH key authentication verified.
- Independent remote access and SSH tunneling require further validation.
- Standalone Ubuntu 24.04 VM deployment remains unverified.
