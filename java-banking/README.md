# NovaLedger - Secure Banking Transaction Platform

Developed for the PayTabs Internship Assessment.

## Overview

NovaLedger is a banking transaction platform featuring
independent backend services, secure transaction processing,
customer dashboards and administrator analytics.

## Key Features

- Independent Gateway and Core Banking services
- Withdrawal and top-up transactions
- Customer authentication
- Administrator dashboard
- Role-based access control
- Transaction history and auditing
- Interactive analytics
- Concurrent transaction protection
- Automated service management
- Automated unit and integration tests

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 21 |
| Framework | Spring Boot 3.5.8 |
| Security | Spring Security |
| Database | H2 |
| Persistence | Spring Data JPA |
| Frontend | React and Vite |
| Charts | Recharts |
| Testing | JUnit, Mockito, MockMvc |
| Build | Maven and npm |
| Environment | Ubuntu WSL2 |

## Architecture

    Customer / Administrator
              |
        React Frontend
          Port 5173
              |
        Gateway Service
          Port 9091
              |
      Core Banking Service
          Port 9092
              |
         H2 Database

The Gateway validates and routes transactions.
Core Banking authenticates cards, manages balances
and records transaction outcomes.

## Prerequisites

- Java 21
- Maven
- Node.js 22
- npm
- OpenSSL
- curl
- Ubuntu Linux or WSL2
- Available ports 5173, 9091 and 9092

## Quick Start

Run from the project root:

    bash scripts/setup.sh
    bash scripts/start.sh

Application URL:

http://localhost:5173/

The startup script attempts to open the browser automatically.

## Service Management

    bash scripts/start.sh
    bash scripts/status.sh
    bash scripts/stop.sh

Stop existing services before running setup.

## Service Endpoints

| Service | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Gateway | http://localhost:9091 |
| Core Banking | http://localhost:9092 |
| Gateway Health | http://localhost:9091/health |
| Core Health | http://localhost:9092/health |

## Demo Customer Accounts

These accounts contain synthetic demonstration data.

| Customer | Card Number | PIN | Initial Balance |
|---|---|---|---|
| Arjun | 4111000000001001 | 2468 | 5000.00 |
| Meera | 4222000000002002 | 1357 | 7500.00 |

Administrator username: admin

The administrator password is generated during initial
setup and must be stored privately.

## Transaction API

Endpoint:

    POST http://localhost:9091/transaction

Example request:

    {
      "card_number": "4111000000001001",
      "pin": "2468",
      "amount": 100,
      "type": "withdraw"
    }

Supported transaction types:

- withdraw
- topup

## Security Features

- HMAC-SHA256 card lookup tokens
- SHA-256 PIN hashing
- BCrypt administrator password hashing
- Masked card numbers
- Internal service authentication
- Role-based authorization
- CSRF protection for browser operations
- HTTP-only session cookies
- Pessimistic database locking
- Externalized security credentials
- No automatic retry of uncertain transactions

Security configuration is stored outside the repository:

    ~/.config/novaledger/secrets.env

## Automated Testing

| Test Suite | Tests |
|---|---:|
| Banking Engine | 12 |
| Transaction Router | 15 |
| Security Integration | 10 |
| Concurrent Transactions | 1 |
| Total | 38 |

Run backend tests from the project root:

    (cd core-banking-service && mvn test)
    (cd gateway-service && mvn test)

Run frontend validation:

    (cd frontend && npm run lint && npm run build)

## Project Structure

    novaledger/
    |-- core-banking-service/
    |-- gateway-service/
    |-- frontend/
    |-- scripts/
    |   |-- setup.sh
    |   |-- start.sh
    |   |-- stop.sh
    |   |-- status.sh
    |-- docs/
    |-- evidence/
    |-- README.md

## Known Limitations

- H2 data resets when Core Banking restarts.
- All accounts contain synthetic demonstration data.
- Services are configured for local loopback access.
- SHA-256 PIN hashing is not production-grade protection.
- The application is not PCI DSS certified.
- Communication failures may cause uncertain outcomes.
- Gateway decline auditing is best-effort during outages.
- Shutdown manages launcher-tracked processes only.
- The frontend uses a Vite development server.

## Development Disclosure

AI assistance was used during implementation, debugging,
testing and documentation.

NovaLedger is an assessment demonstration and is not
intended to process real payment card information.


## Additional Documentation

- [API Reference](docs/API.md)
- [System Architecture](docs/ARCHITECTURE.md)
- [Security Design](docs/SECURITY.md)
- [Testing Report](docs/TESTING.md)

## Assessment traceability

- [Assessment test case mapping](docs/ASSESSMENT-TRACEABILITY.md)
- [Security and known limitations](docs/SECURITY.md)
- [UI screenshot evidence](evidence/screenshots/)
