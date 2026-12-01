# Java banking POC (independent implementation)
This implementation was written separately from the supplied third-party reference archive, which is not included because no license was supplied. Review your assessment's rules on AI assistance and disclose assistance as required.

## Setup (Windows PowerShell)
Install JDK 21 and Maven 3.9+, then run `java -version` and `mvn -version`. From this folder run `mvn clean test package`. In two separate terminals set the same internal key (choose your own random value):

```powershell
$env:BANK_INTERNAL_KEY='replace-with-a-long-random-local-secret'
java -jar target/banking-1.0.0.jar --spring.profiles.active=core --server.port=8082
```

```powershell
$env:BANK_INTERNAL_KEY='replace-with-a-long-random-local-secret'
$env:BANK_ADMIN_PASSWORD='choose-a-local-demo-password'
java -jar target/banking-1.0.0.jar --spring.profiles.active=gateway --server.port=8081
```

Open http://127.0.0.1:8081. Customer demo cards: 4123456789012345 / 1234 and 4222222222222222 / 5678. Admin username: admin; password is the environment value. Both start at 1000. Restart core to reset data.

## API examples
In PowerShell:
```powershell
Invoke-RestMethod -Uri http://127.0.0.1:8081/transaction -Method Post -ContentType 'application/json' -Body '{"card_number":"4123456789012345","pin":"1234","amount":200,"type":"withdraw"}'
Invoke-RestMethod -Uri http://127.0.0.1:8081/transaction -Method Post -ContentType 'application/json' -Body '{"card_number":"4123456789012345","pin":"1234","amount":50,"type":"topup"}'
```
For curl (Bash):
```bash
curl -H 'Content-Type: application/json' -d '{"card_number":"4123456789012345","pin":"1234","amount":200,"type":"withdraw"}' http://127.0.0.1:8081/transaction
```
Postman: POST same URL, Body raw JSON as above. System 2 /process is internal and requires X-Internal-Key. Business declines return JSON status FAILED; HTTP 200 is intentional for processed requests.

## Architecture and limitations
Two JVM processes from one Spring Boot artifact, gateway routes supported cards to /process and sends rejected requests to a separate audit endpoint. Core holds synchronized maps, decimal balances, SHA-256 PIN hashes and HMAC card lookup tokens; history shows masked card numbers. UI uses Thymeleaf and server sessions with role checks, not React. Uses maps rather than H2 and manual session authorization rather than Spring Security; these differ from the Java stack suggested in the PDF. Local demo only: no TLS, rate limiting, production PIN protection or persistent ledger. Never use real cards. Demo PINs are source fixtures, not stored plaintext in the card map. Both servers bind to loopback. Do not expose publicly.

## Tests and evidence
Core smoke test executed using JDK 21; see core-test-output.txt. Maven/JUnit and HTTP/UI integration have not been run in the preparation environment. Run `mvn test` locally. Test valid withdrawal/top-up, wrong PIN, unknown card, unsupported range, negative amount and insufficient balance. Log in as each customer, verify only own history and balance, top up, then log in as admin and verify all entries. Verify wrong login fails and admin cannot top up. Capture genuine screenshots and record actual results before submission.
