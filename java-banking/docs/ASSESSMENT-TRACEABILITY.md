# Assessment Test Case Traceability

This document maps the Java Banking internship assessment
requirements to NovaLedger's automated tests and UI evidence.

| Assessment test case | Verification reference |
|---|---|
| Successful withdrawal | Core and Gateway automated transaction tests |
| Successful top-up | Core and Gateway automated transaction tests |
| Invalid card decline | Core Banking validation tests |
| Invalid PIN decline | Core Banking authentication tests |
| Insufficient balance decline | Core Banking withdrawal tests |
| Unsupported card range | Gateway routing tests |
| Super Admin views all transactions | Admin dashboard and global transaction ledger screenshots |
| Customer views own transactions | Customer transaction history screenshots and role-based security tests |
| Customer views balance | Customer dashboard screenshots |
| Customer initiates top-up | Customer top-up confirmation and transaction history screenshots |

## Automated test locations

- core-banking-service/src/test/
- gateway-service/src/test/

## UI evidence

Screenshots are available in:

- evidence/screenshots/

The screenshots demonstrate customer banking operations,
transaction monitoring and Super Admin functionality.

## Verification commands

From the java-banking directory:

    mvn -f core-banking-service/pom.xml test
    mvn -f gateway-service/pom.xml test

## Scope and limitations

NovaLedger is an educational proof of concept using an
in-memory database. Transaction data resets when the
application restarts.

See SECURITY.md for known security limitations.
