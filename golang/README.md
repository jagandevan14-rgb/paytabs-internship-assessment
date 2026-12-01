# Transaction Processing Engine
A Go standard-library payment switch simulation with in-memory maps and mutex-protected balances and history.

## Setup and run
Install Go 1.23 or newer. From this folder:
```sh
go test -race ./...
go run .
```
Server: http://127.0.0.1:8080. Data resets on restart.

## API examples (curl)
```sh
curl -X POST http://127.0.0.1:8080/api/transaction -H 'Content-Type: application/json' -d '{"cardNumber":"4123456789012345","pin":"1234","type":"withdraw","amount":200}'
curl -X POST http://127.0.0.1:8080/api/transaction -H 'Content-Type: application/json' -d '{"cardNumber":"4123456789012345","pin":"1234","type":"topup","amount":100}'
curl http://127.0.0.1:8080/api/card/balance/4123456789012345
curl http://127.0.0.1:8080/api/card/transactions/4123456789012345
```
First response on fresh startup: `{"status":"SUCCESS","respCode":"00","balance":800}`. After topup balance is 900.

## Postman
Import `postman_collection.json` and run requests in order. Demo active card: 4123456789012345; blocked card: 4123456789012346; demo PIN: 1234. Never use real card data.

## Design decisions
Amounts are positive whole units (int64); decimal amounts are not supported. HTTP 200 indicates success, 400 indicates rejected transactions or malformed requests, and 404 indicates unknown cards on GET. Codes 00, 05, 06, 99 follow the assessment; 12 and 13 are additional codes for invalid requests/types and amounts. Blocked cards use 05. All decoded transaction attempts are recorded, including failures; malformed JSON is not a transaction record. Unknown-card attempts are recorded internally but GET endpoints reject unknown cards. IDs are unique within one process lifetime. PINs are hashed with SHA-256 and compared in constant time; only hashes are retained in card storage. The sample PIN is public fixture data, not a real secret. No PIN is logged. GET endpoints are unauthenticated as specified; this local-only demo is not production-ready. Real payment systems require stronger PIN handling, authentication, TLS, durable storage, idempotency, and access controls.
