# NovaLedger Testing Report

## 1. Testing Strategy

NovaLedger uses unit tests, security integration tests,
database concurrency tests and manual functional testing.

## 2. Automated Test Inventory

| Test Suite | Test Count |
|---|---:|
| BankingEngineTest | 12 |
| TransactionRouterTest | 15 |
| SecurityIntegrationTest | 10 |
| ConcurrencyIntegrationTest | 1 |
| Total | 38 |

## 3. Banking Engine Coverage

- Successful withdrawal
- Successful top-up
- Invalid card
- Invalid PIN
- Unsupported card range
- Insufficient balance
- Unsupported transaction type
- Negative amount
- Zero amount
- Invalid decimal precision
- Full balance withdrawal
- Failed transaction recording

## 4. Gateway Coverage

- Valid withdrawal forwarding
- Valid top-up forwarding
- Unsupported card rejection
- Invalid card format
- Invalid PIN format
- Unsupported transaction type
- Negative amount
- Zero amount
- Excessive transaction amount
- Invalid decimal precision
- Backend communication failure
- Missing backend response
- Masked decline auditing
- Audit service unavailability
- Null request handling

## 5. Security Integration Coverage

- Anonymous customer access rejection
- Anonymous administrator access rejection
- Customer access to administrator API rejection
- Administrator access to customer API rejection
- Authorized administrator transaction access
- Login without CSRF rejection
- Logout without CSRF rejection
- Public health endpoint
- CSRF token endpoint
- Public transaction endpoint

## 6. Concurrency Integration Test

Initial account balance: 5000.00

Concurrent withdrawal requests: 4000.00 each

Expected results:

- Successful withdrawals: 1
- Declined withdrawals: 1
- Final balance: 1000.00

The integration test verifies the final database balance
and transaction ledger count.

## 7. Manual Customer Verification

- Customer login
- Account balance display
- Masked card display
- Successful top-up
- Updated account balance
- Transaction history
- Invalid PIN rejection
- Cross-account top-up rejection
- Session persistence and logout

## 8. Manual Administrator Verification

- Administrator login
- Total transaction count
- Successful transaction count
- Failed transaction count
- Transaction volume
- Transaction outcome chart
- Transaction type chart
- Global transaction ledger
- Transaction search
- Status filtering
- Dashboard refresh
- Logout

## 9. Automation Verification

- Setup script
- Startup script
- Automatic browser opening
- Service health checks
- Process tracking
- Controlled shutdown
- Application restart

## 10. Reproduce Automated Tests

From the project root:

    (cd core-banking-service && mvn test)
    (cd gateway-service && mvn test)
    (cd frontend && npm run lint)
    (cd frontend && npm run build)

## 11. Evidence

Execution logs are maintained in the evidence directory.

Test inventory describes implemented test coverage.
Actual execution results should be verified against
the Maven test reports and captured execution logs.

## 12. Testing Limitations

- No independent penetration testing.
- No production-scale load testing.
- No payment network integration testing.
- No automated browser end-to-end test suite.
- No independent clean-machine installation verification.

