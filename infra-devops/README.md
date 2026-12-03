# Infrastructure & DevOps assessment

Status: implementation tested and evidence collected on Ubuntu WSL2; standalone Ubuntu 24.04 VM validation remains pending. Use a disposable Ubuntu 24.04 LTS VM with console access, not an existing production host. Suggested 2 CPUs, 4 GB RAM, 25 GB disk. Use NAT plus host-only networking or a trusted bridged network. Take a snapshot first. Commands below are run from this folder on the VM unless noted.

## 1. Linux setup and hardening

```bash
sudo apt update
sudo apt install -y openssh-server nginx ufw libpam-pwquality rsyslog prometheus-node-exporter curl traceroute docker.io
sudo hostnamectl set-hostname server01
sudo adduser adminuser
sudo adduser appuser
sudo usermod -aG sudo adminuser
sudo install -m 644 config/pwquality.conf /etc/security/pwquality.conf.d/99-paytabs.conf
sudo chage -M 90 -m 1 -W 14 adminuser
sudo chage -M 90 -m 1 -W 14 appuser
sudo systemctl enable --now ssh rsyslog nginx
```
Set strong unique passwords interactively; never commit passwords. On Windows PowerShell generate a key (`ssh-keygen -t ed25519`) and copy only its public key to the VM console or existing SSH session. As adminuser on VM, run `mkdir -p ~/.ssh; chmod 700 ~/.ssh`, paste the public key into `~/.ssh/authorized_keys` and run `chmod 600 ~/.ssh/authorized_keys`. Verify a separate `ssh adminuser@SERVER_IP` session and `sudo -v` before proceeding. Keep console and existing session open.

```bash
sudo install -m 644 config/sshd.conf /etc/ssh/sshd_config.d/00-paytabs.conf
sudo sshd -t && sudo systemctl reload ssh
sudo sshd -T | grep -E 'permitrootlogin|passwordauthentication|pubkeyauthentication|kbdinteractiveauthentication'
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable
sudo ufw status verbose
id adminuser; id appuser
sudo chage -l adminuser
```
Check effective SSH settings and reconnect with key. If incorrect, fix from console before closing session. On a fresh VM verify there are no other UFW allow rules. Port 443 is allowed as requested; TLS is not configured by this assessment. Verify PAM password quality is enabled (`grep pam_pwquality /etc/pam.d/common-password`); change passwords interactively after applying policy if needed. Update the existing 127.0.1.1 hostname entry in `/etc/hosts` to server01.

## 2. Nginx hosting

```bash
sudo install -d -m 755 /var/www/paytabs
sudo install -m 644 website/index.html /var/www/paytabs/index.html
sudo install -m 644 config/nginx.conf /etc/nginx/sites-available/paytabs
sudo ln -sfn /etc/nginx/sites-available/paytabs /etc/nginx/sites-enabled/paytabs
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx
hostname -I
curl -i http://localhost
curl -i http://SERVER_IP
sudo tail /var/log/nginx/paytabs-access.log
sudo tail /var/log/nginx/paytabs-error.log
```
Replace SERVER_IP with VM address. From Windows add `SERVER_IP server01` to the hosts file as administrator for hostname resolution; test browser and curl from Windows as well. Website content is a chosen sample because the brief does not specify text.

## 3. Monitoring

```bash
sudo install -D -m 644 config/node-exporter.override.conf /etc/systemd/system/prometheus-node-exporter.service.d/override.conf
sudo systemctl daemon-reload
sudo systemctl enable --now prometheus-node-exporter
sudo systemctl restart prometheus-node-exporter
curl -fsS http://127.0.0.1:9100/metrics | grep -E '^node_(cpu_seconds_total|memory_MemAvailable_bytes|filesystem_avail_bytes|network_receive_bytes_total|boot_time_seconds|systemd_unit_state)' | head -40
curl -fsS http://127.0.0.1:9100/metrics | grep 'node_systemd_unit_state.*state="active"'
```
Verify nginx, ssh and rsyslog each have active state 1. If exporter fails, inspect journal and installed binary path. Metrics remain on loopback.

### Bonus Prometheus and Grafana
Install `sudo apt install prometheus`, copy `config/prometheus.yml` and `config/paytabs-alerts.yml` to `/etc/prometheus/`, set `--web.listen-address=127.0.0.1:9090` in the package's `/etc/default/prometheus` ARGS (preserve existing flags), run `promtool check config /etc/prometheus/prometheus.yml` then restart prometheus. Verify `curl http://127.0.0.1:9090/-/ready`. Install Grafana from its official Ubuntu instructions (https://grafana.com/docs/grafana/latest/setup-grafana/installation/debian/), set `http_addr = 127.0.0.1` in the server section of `/etc/grafana/grafana.ini`, enable and start grafana-server. From Windows run `ssh -L 3000:127.0.0.1:3000 -L 9090:127.0.0.1:9090 adminuser@SERVER_IP`. Open localhost:3000, change initial credentials, add Prometheus data source http://127.0.0.1:9090 and create panels using `monitoring.md`. Alerts are evaluated in Prometheus; external notification delivery is not configured.

## 4. Troubleshooting drill
On the disposable VM only, simulate an outage with `sudo systemctl stop nginx`. Record actual results of `ping -c 3 SERVER_IP`, `curl -v http://localhost`, `sudo ss -tulpn`, `systemctl status nginx --no-pager`, `sudo journalctl -u nginx -n 30 --no-pager`. Expected root cause in this controlled drill: stopped nginx, no port 80 listener. Restore immediately with `sudo nginx -t && sudo systemctl start nginx`; verify curl locally and from Windows. Document actual observations, not expected results, in evidence.

## 5. Automation
`chmod +x healthcheck.sh; ./healthcheck.sh` reports CPU utilization sampled over one second, memory based on MemAvailable, root disk usage, uptime, hostname, Nginx status and top five processes by RSS.

## 6. Documentation
See `architecture.md`, this runbook, `monitoring.md` and `evidence/README.md`.

## 7. Docker deployment
```bash
sudo systemctl enable --now docker
sudo docker build -t paytabs-nginx:lab .
sudo docker run -d --name paytabs-web --restart unless-stopped -p 127.0.0.1:8080:80 paytabs-nginx:lab
sudo docker ps
curl -i http://127.0.0.1:8080
sudo docker logs paytabs-web
sudo docker inspect --format '{{.HostConfig.RestartPolicy.Name}}' paytabs-web
```
Image: packaged application and dependencies. Container: running instance of an image. Port mapping: host 8080 forwards to container 80. Loopback binding deliberately differs from the PDF example to avoid exposing a fourth inbound port or Docker bypassing UFW. Logs: container stdout/stderr. Restart policy unless-stopped restarts after failures or daemon restart unless manually stopped. Cleanup: `sudo docker rm -f paytabs-web`.

## Implementation Results

Implementation date: December 2, 2026

### Environment

- Operating system: Ubuntu 26.04.1 LTS
- Platform: WSL2
- Hostname: server01

### Completed Implementation

- Linux user and group management
- Administrator and application user separation
- Password complexity and expiration policies
- SSH public key authentication
- Root SSH login disabled
- SSH password authentication disabled
- UFW firewall configuration
- Custom Nginx website deployment
- Prometheus monitoring
- Node Exporter system metrics
- Grafana monitoring dashboard
- Prometheus alert rules and testing
- Controlled Nginx outage and recovery
- Automated system health check script
- Docker website deployment
- Docker restart policy
- Loopback-only monitoring and Docker ports

### Verification Results

- All seven infrastructure services active
- Nginx configuration validation successful
- Website returned HTTP 200 OK
- Prometheus targets returned up = 1
- Grafana database health verified
- NginxDown alert tested successfully
- ExporterDown alert tested successfully
- LowDiskSpace alert passed synthetic testing
- Docker website returned HTTP 200 OK
- 59 evidence files recorded at final audit
- No empty evidence files at final audit

### Security Configuration

| Service | Listening Address |
|---|---|
| SSH | All interfaces:22 |
| Nginx | All interfaces:80 |
| Grafana | 127.0.0.1:3000 |
| Docker | 127.0.0.1:8080 |
| Prometheus | 127.0.0.1:9090 |
| Node Exporter | 127.0.0.1:9100 |

### Documentation

- architecture.md
- monitoring.md
- incident-report.md
- evidence/final-audit.txt

### Limitations

The implementation was tested using Ubuntu
WSL2 rather than a standalone Ubuntu 24.04 VM.

Independent remote-machine access and
hostname persistence after WSL restart
require further verification.

Port 443 is permitted by the firewall,
but TLS is not deployed.


### Original assessment Docker command

The assessment specifies:

```sh
docker run -d --name nginx -p 8080:80 nginx
```

The implemented WSL2 lab instead uses the custom image
paytabs-nginx:lab, container paytabs-web, a loopback-only
port binding, and an unless-stopped restart policy.

The assessment command is included for reference and was
not the exact deployment command used in this lab.

Both deployments cannot use port 8080 simultaneously.

### Alertmanager limitation

Prometheus evaluates the three configured alert rules.
Alertmanager is not deployed in this WSL2 lab.

The unused Alertmanager endpoint on port 9093 has been
removed from the Prometheus configuration.

Alert evaluation is supported, but external alert
notification delivery has not been implemented or verified.
