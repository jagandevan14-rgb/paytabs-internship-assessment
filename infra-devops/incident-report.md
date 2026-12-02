# Incident Report - Nginx Service Outage

## Incident Summary

- Date: December 1, 2026
- Environment: Ubuntu WSL2
- Incident type: Controlled service outage
- Affected service: Nginx
- Status: Resolved

## Symptoms

The website became unavailable on port 80.
The curl command returned error code 7,
indicating that the connection could not
be established.

## Investigation

The following diagnostic commands were used:

    curl -I http://localhost
    sudo systemctl status nginx
    sudo journalctl -u nginx

The systemctl output confirmed that Nginx
was inactive (dead).

System logs recorded a successful service
shutdown at 18:28:17 UTC.

## Root Cause

The Nginx service was intentionally stopped
during a controlled outage simulation.

This was not an unexpected application crash.

## Recovery

The service was restored using:

    sudo systemctl start nginx

Website availability was verified using:

    curl -I http://localhost

The server returned HTTP 200 OK at
18:29:00 UTC.

## Recovery Timeline

- 18:28:17 UTC: Service stopped.
- Connection failure confirmed.
- Service status and logs investigated.
- Nginx service restored.
- 18:29:00 UTC: HTTP recovery verified.

Time from recorded shutdown to verified
recovery: 43 seconds.

## Preventive Recommendations

- Monitor Nginx service availability.
- Configure Prometheus alert rules.
- Review system and application logs.
- Perform regular health checks.
- Maintain documented recovery procedures.

## Supporting Evidence

- evidence/04-outage-curl.txt
- evidence/04-outage-status.txt
- evidence/04-outage-logs.txt
- evidence/04-recovery-curl.txt
- evidence/04-recovery-status.txt

## Conclusion

The controlled outage was successfully
diagnosed and resolved. Local website
availability was restored and verified
through an HTTP 200 OK response.

Independent remote recovery was not verified.
