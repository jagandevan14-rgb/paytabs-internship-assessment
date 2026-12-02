# PayTabs Internship Assessment

A collection of three technical assessment projects covering payment processing, full-stack banking application development, and IT infrastructure management.

## Project Overview

| Track | Project | Technology |
|---|---|---|
| Golang | Transaction Processing Engine | Go, REST APIs |
| Java | NovaLedger Banking Platform | Java 21, Spring Boot, React, H2 |
| Infra & DevOps | Infrastructure Management | Ubuntu, Nginx, Docker, Prometheus, Grafana |

## 1. Golang - Transaction Processing Engine

A backend payment processing engine implementing:

- Card validation and transaction routing
- SHA-256 PIN hashing
- Withdrawal and top-up operations
- Balance management
- Transaction history
- Concurrent transaction handling
- Automated testing

[View Golang Project](./golang/)

## 2. Java - NovaLedger Banking Platform

NovaLedger is a full-stack banking proof of concept with two independent backend services and a modern React frontend.

### Features

- Gateway service for transaction validation and routing
- Core banking service for transaction processing
- Customer and administrator dashboards
- Role-based authentication and authorization
- H2 in-memory database
- SHA-256 PIN hashing and HMAC card tokenization
- Transaction analytics and filtering
- Concurrent withdrawal protection
- 38 automated test cases
- Automated setup and service management

### Quick Start

From the repository root:

    cd java-banking
    bash scripts/setup.sh
    bash scripts/start.sh

Open http://localhost:5173 in your browser.

### Service Ports

| Service | Port |
|---|---|
| React Frontend | 5173 |
| Gateway Service | 9091 |
| Core Banking Service | 9092 |

See the project README for prerequisites, demo credentials, administrator setup, API examples and testing instructions.

[View NovaLedger Project](./java-banking/)

## 3. Infrastructure & DevOps

An infrastructure assessment implemented in an Ubuntu WSL2 environment.

### Features

- Linux administration and security hardening
- SSH configuration and user management
- Nginx web application hosting
- Prometheus and Node Exporter monitoring
- Grafana dashboards
- Docker deployment
- Network and service troubleshooting
- Automated system health checks
- Infrastructure documentation and validation evidence

[View Infrastructure Project](./infra-devops/)

## Repository Structure

    paytabs-internship-assessment/
    |-- golang/
    |-- java-banking/
    |   |-- core-banking-service/
    |   |-- gateway-service/
    |   |-- frontend/
    |   |-- scripts/
    |   |-- docs/
    |   |-- evidence/
    |   |-- README.md
    |-- infra-devops/
    |-- README.md

## Documentation and Testing

Each project contains its own implementation, setup instructions, testing information and supporting evidence.

## Security and Limitations

These projects are educational proofs of concept using synthetic demonstration data.

NovaLedger uses an in-memory database, so transaction history resets when the core banking service restarts.

Infrastructure validation was performed in WSL2. Independent server deployment has not been verified.

The implementations are not intended for production financial processing.

## AI Assistance Disclosure

AI assistance was used during development, debugging, testing and documentation.

## Purpose

Submitted as part of the PayTabs Internship Technical Assessment.
