# NovaLedger System Architecture

## 1. Architecture Overview

NovaLedger follows a service-oriented architecture
with three independently running application components.

    +----------------+    +----------------+
    |    Customer    |    | Administrator  |
    +-------+--------+    +--------+-------+
            |                      |
            +----------+-----------+
                       |
             +---------v----------+
             |   React Frontend   |
             |     Port 5173      |
             +---------+----------+
                       |
             +---------v----------+
             |  Gateway Service   |
             |     Port 9091      |
             +---------+----------+
                       |
             +---------v----------+
             | Core Banking       |
             |     Port 9092      |
             +---------+----------+
                       |
             +---------v----------+
             | H2 Database        |
             | Accounts & Ledger  |
             +--------------------+

## 2. Component Responsibilities

### React Frontend

- Customer and administrator login
- Customer balance display
- Transaction history
- Customer top-up interface
- Administrator analytics
- Transaction search and filtering
- Session-based authentication

### Gateway Service

- Request validation
- Card range validation
- Transaction routing
- Customer and administrator authentication
- Role-based access control
- Session management
- CSRF protection
- Communication failure handling

### Core Banking Service

- Card lookup and verification
- PIN verification
- Balance management
- Transaction processing
- Transaction auditing
- Database locking
- Account information retrieval

### H2 Database

- Card account records
- Account balances
- Transaction ledger
- Transaction references
- Transaction timestamps

## 3. Transaction Processing Flow

    Incoming Transaction
             |
             v
    Validate Request Fields
             |
             v
    Validate Card Range
             |
       +-----+-----+
       |           |
    Invalid       Valid
       |           |
    Decline        v
              Core Banking
                   |
              Verify Card
                   |
              Verify PIN
                   |
              Lock Account
                   |
           Process Transaction
                   |
            Update Balance
                   |
            Record Outcome
                   |
            Return Response

Invalid requests are declined without changing balances.

## 4. Withdrawal Processing

1. Validate transaction request.
2. Locate and lock the account.
3. Verify card status and PIN.
4. Check available balance.
5. Deduct the requested amount.
6. Save the transaction record.
7. Return the transaction reference and balance.

Insufficient funds result in response code 99.

## 5. Top-Up Processing

1. Validate transaction request.
2. Locate and lock the account.
3. Verify card status and PIN.
4. Validate the resulting balance.
5. Increase the account balance.
6. Record the successful transaction.
7. Return the updated balance.

Customer dashboard top-ups additionally verify that
the supplied card belongs to the authenticated customer.

## 6. Authentication Architecture

    Login Request
          |
          v
    Spring Security
          |
     Identify Role
          |
    +-----+------+
    |            |
 Customer      Admin
    |            |
 Core Card     BCrypt
 Verification  Verification
    |            |
    +-----+------+
          |
    Authenticated Session
          |
    Role-Based Dashboard

## 7. Data Model

### Card Entity

- id
- cardToken
- lastFour
- holderName
- pinHash
- balance
- active
- version

### TransactionRecord Entity

- referenceId
- cardId
- maskedCard
- type
- amount
- status
- reason
- timestamp

Gateway-level declines may have no associated card ID.

## 8. Concurrent Transaction Protection

The banking engine uses transactional database operations
and pessimistic account locking.

Example:

Initial balance: 5000

Two concurrent withdrawal requests: 4000 each

Expected outcome:

- One successful withdrawal
- One insufficient-balance decline
- Final balance: 1000

This behavior is covered by an automated integration test.

## 9. Failure Handling

When Core Banking is unreachable or a transaction
response cannot be confirmed, the Gateway returns
an UNKNOWN outcome with response code 91.

Automatic retries are avoided because the original
transaction might already have been committed.

Gateway-level decline auditing is best-effort when
Core Banking is unavailable.

## 10. Design Decisions

| Decision | Rationale |
|---|---|
| Separate backend services | Separation of responsibilities |
| H2 database | Lightweight assessment environment |
| BigDecimal | Decimal monetary calculations |
| HMAC card tokens | Avoid storing raw card numbers |
| UUID references | Unique transaction identification |
| Pessimistic locking | Prevent concurrent balance conflicts |
| Session authentication | Browser-based role management |
| React dashboards | Interactive user experience |
| Externalized secrets | Keep runtime credentials outside Git |

## 11. Deployment Limitations

NovaLedger is designed for local assessment execution.

Production deployment would require additional controls,
including TLS, durable storage, stronger PIN protection,
rate limiting, idempotency, reconciliation, monitoring
and payment security compliance.

