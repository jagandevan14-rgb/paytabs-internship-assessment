# NovaLedger API Reference

## 1. Base URLs

Gateway: http://localhost:9091
Core Banking: http://localhost:9092
Frontend: http://localhost:5173

## 2. Transaction Processing

Method: POST
Endpoint: /transaction
Content-Type: application/json

### Request Fields

| Field | Type | Validation |
|---|---|---|
| card_number | String | Exactly 16 digits |
| pin | String | Exactly 4 digits |
| amount | Decimal | Positive, maximum 1000000, up to 2 decimal places |
| type | String | withdraw or topup |

Only card numbers beginning with 4 are routed
to Core Banking.

### Example Withdrawal

    curl -X POST http://localhost:9091/transaction \
      -H "Content-Type: application/json" \
      -d '{"card_number":"4111000000001001","pin":"2468","amount":100,"type":"withdraw"}'

### Example Top-Up

    curl -X POST http://localhost:9091/transaction \
      -H "Content-Type: application/json" \
      -d '{"card_number":"4111000000001001","pin":"2468","amount":500,"type":"topup"}'

### Example Successful Response

    {
      "referenceId": "<generated-uuid>",
      "status": "SUCCESS",
      "respCode": "00",
      "message": "<success-message>",
      "balance": 4900.00
    }

The reference ID and balance depend on the actual
transaction and current account state.

## 3. Transaction Response Codes

| Code | Description |
|---|---|
| 00 | Transaction successful |
| 05 | Invalid card |
| 06 | Invalid PIN |
| 12 | Unsupported transaction type |
| 13 | Invalid amount |
| 14 | Unsupported card range |
| 30 | Invalid request |
| 62 | Card blocked |
| 91 | Transaction outcome uncertain |
| 99 | Insufficient balance |

Business declines are returned in the transaction
response body. Clients must inspect status and respCode,
not only the HTTP status.

## 4. Authentication APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/auth/csrf | Public |
| POST | /api/auth/login | Public with CSRF |
| GET | /api/auth/me | Authenticated |
| POST | /api/auth/logout | Authenticated with CSRF |

Login uses application/x-www-form-urlencoded.

Fields:

- username: Customer card number or administrator username
- password: Customer PIN or administrator password

Browser authentication uses session cookies.

Refresh the CSRF token after login and logout.

## 5. Customer APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/customer/account | Customer |
| GET | /api/customer/history | Customer |
| POST | /api/customer/topup | Customer with CSRF |

Customer identity is derived from the authenticated
session rather than a user-supplied customer ID.

Top-up requires verification of the customer's card
number and PIN.

## 6. Administrator APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/admin/transactions | Administrator |
| GET | /api/admin/summary | Administrator |

Summary fields:

- totalTransactions
- successfulTransactions
- failedTransactions
- transactionVolume
- successRate

Transaction volume is the sum of successful transaction
amounts, including withdrawals and top-ups.

## 7. Internal Core Banking APIs

These endpoints require internal HTTP Basic authentication.

| Method | Endpoint |
|---|---|
| POST | /process |
| POST | /internal/authenticate |
| POST | /internal/declines |
| GET | /internal/customers/{id} |
| GET | /internal/customers/{id}/history |
| GET | /internal/transactions |

Internal credentials are configured outside the repository.

## 8. Health Endpoints

    curl http://localhost:9091/health
    curl http://localhost:9092/health

Health endpoints indicate application responsiveness.
They are not comprehensive database readiness checks.

## 9. HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 | Request processed successfully |
| 400 | Malformed request |
| 401 | Authentication required or failed |
| 403 | Access denied or invalid CSRF token |
| 404 | Resource not found |

## 10. Failure Handling

If a transaction outcome is UNKNOWN with response
code 91, verify transaction history before retrying.

Automatic retries are intentionally avoided to reduce
the risk of duplicate balance changes.

Decline auditing is best-effort when Core Banking
is unavailable.

## 11. Security Notes

- Only synthetic card information should be used.
- Raw card numbers and PINs are not stored in the ledger.
- Card numbers are masked in transaction history.
- Internal credentials must never be committed.
- Local HTTP is used for assessment demonstration.
- Production deployment requires additional security,
  transport encryption and compliance controls.

