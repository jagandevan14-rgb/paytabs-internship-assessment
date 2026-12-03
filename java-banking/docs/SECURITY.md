# NovaLedger Security Design

## 1. Security Objectives

- Protect sensitive card information.
- Prevent unauthorized account access.
- Prevent unauthorized balance modifications.
- Maintain transaction audit records.
- Prevent concurrent withdrawal conflicts.
- Separate customer and administrator privileges.

## 2. Implemented Security Controls

| Control | Implementation |
|---|---|
| Card protection | HMAC-SHA256 lookup tokens |
| PIN verification | SHA-256 hashing |
| Administrator password | BCrypt with cost factor 12 |
| Internal authentication | HTTP Basic with externalized secret |
| Authorization | Spring Security role-based access |
| Session protection | HTTP-only cookies |
| Session fixation | Session ID rotation |
| CSRF protection | Token validation for browser operations |
| Database concurrency | Pessimistic locking |
| Data exposure | Masked card numbers |
| Secret management | External configuration file |
| Network exposure | Local loopback binding |

## 3. Card Information Protection

Raw card numbers are converted into keyed HMAC-SHA256
tokens for database lookup.

The database stores the token and last four digits
instead of the complete card number.

Transaction history displays masked card numbers.

## 4. Authentication

Customers authenticate using their card number and PIN.

Administrators authenticate using a username and a
BCrypt-protected password.

Internal service requests require separate credentials.

## 5. Authorization Matrix

| Operation | Anonymous | Customer | Admin |
|---|---|---|---|
| Login | Allowed | Allowed | Allowed |
| Public transaction API | Allowed | Allowed | Allowed |
| Customer balance | Denied | Own account | Denied |
| Customer history | Denied | Own account | Denied |
| Dashboard top-up | Denied | Own account | Denied |
| Global transaction history | Denied | Denied | Allowed |
| Administrator analytics | Denied | Denied | Allowed |

The public transaction API requires card and PIN
verification before changing an account balance.

## 6. Transaction Integrity

The banking engine validates monetary amounts and
uses BigDecimal for monetary calculations.

Database transactions and pessimistic locking prevent
conflicting concurrent balance modifications.

Failed transactions do not modify account balances.

## 7. Secret Management

Runtime security configuration is stored in:

    ~/.config/novaledger/secrets.env

The configuration directory uses permission 700.
The secrets file uses permission 600.

Runtime credentials must never be committed to Git.

## 8. Threat Mitigation

| Threat | Mitigation |
|---|---|
| Unauthorized dashboard access | Authentication and role checks |
| Cross-account access | Session-derived customer identity |
| Cross-account top-up | Card ownership verification |
| CSRF | CSRF token validation |
| Concurrent overdraft | Database account locking |
| Card exposure in history | Card masking |
| Duplicate changes after timeout | No automatic transaction retry |
| Credential exposure in Git | Externalized secrets |

## 9. Production Security Limitations

This application is intended for assessment use only.

Additional production controls would include:

- HTTPS and encrypted internal communication
- Hardware-backed PIN protection
- Rate limiting and account lockout
- Durable and encrypted database storage
- Centralized secret management
- Transaction idempotency
- Automated transaction reconciliation
- Tamper-resistant audit records
- Security monitoring and alerting
- Independent penetration testing
- Applicable payment security compliance

SHA-256 PIN hashing follows the assessment design
but is not sufficient for production PIN protection.

NovaLedger is not PCI DSS certified.


## Known limitation: PIN guessing and brute-force protection

The public POST /transaction endpoint currently does not
implement rate limiting, failed PIN attempt counters,
temporary card lockouts, or brute-force detection.

Although PINs are hashed using SHA-256 as required by the
assessment, hashing alone does not prevent repeated online
PIN guessing.

This implementation is intended for a local educational
proof of concept and must not be exposed as a production
banking service.

Production security improvements would include:

- Per-card and per-client request rate limiting.
- Failed authentication attempt monitoring.
- Temporary lockouts with controlled recovery.
- Progressive delays after failed PIN attempts.
- Security alerts for suspicious transaction activity.
- Production-grade PIN protection and verification.
- TLS and authenticated transaction clients.
