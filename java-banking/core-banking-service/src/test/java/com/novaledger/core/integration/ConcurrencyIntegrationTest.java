package com.novaledger.core.integration;

import com.novaledger.core.dto.TransactionRequest;
import com.novaledger.core.dto.TransactionResponse;
import com.novaledger.core.model.Card;
import com.novaledger.core.repository.CardRepository;
import com.novaledger.core.repository.TransactionRepository;
import com.novaledger.core.security.CryptoService;
import com.novaledger.core.service.BankingEngine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = {
        "spring.datasource.url=jdbc:h2:mem:concurrencytest",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "BANK_CARD_SECRET=novaledger-concurrency-test-secret-2026",
        "BANK_INTERNAL_KEY=novaledger-concurrency-internal-key-2026"
    }
)
class ConcurrencyIntegrationTest {

    @Autowired
    private BankingEngine engine;

    @Autowired
    private CardRepository cards;

    @Autowired
    private TransactionRepository ledger;

    @Autowired
    private CryptoService crypto;

    @Test
    void simultaneousWithdrawalsCannotOverspend()
            throws Exception {

        String number = "4333000000003003";
        String pin = "5678";
        String token = crypto.cardToken(number);

        Card card = new Card(
            token,
            "3003",
            "Concurrency Test Customer",
            crypto.hashPin(pin),
            new BigDecimal("5000.00")
        );

        cards.saveAndFlush(card);

        long initialLedgerCount = ledger.count();

        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        Callable<TransactionResponse> withdrawal = () -> {
            ready.countDown();

            if (!start.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                    "Start signal timed out"
                );
            }

            return engine.process(
                new TransactionRequest(
                    number,
                    pin,
                    new BigDecimal("4000.00"),
                    "withdraw"
                )
            );
        };

        try {
            Future<TransactionResponse> first =
                executor.submit(withdrawal);

            Future<TransactionResponse> second =
                executor.submit(withdrawal);

            assertTrue(ready.await(10, TimeUnit.SECONDS));

            start.countDown();

            List<TransactionResponse> results = List.of(
                first.get(30, TimeUnit.SECONDS),
                second.get(30, TimeUnit.SECONDS)
            );

            long successful = results.stream()
                .filter(r -> "SUCCESS".equals(r.status()))
                .count();

            long insufficient = results.stream()
                .filter(r -> "99".equals(r.respCode()))
                .count();

            assertEquals(1, successful);
            assertEquals(1, insufficient);

            Card updated = cards.findByCardToken(token)
                .orElseThrow();

            assertEquals(
                0,
                updated.getBalance().compareTo(
                    new BigDecimal("1000.00")
                )
            );

            assertEquals(
                initialLedgerCount + 2,
                ledger.count()
            );

            System.out.println(
                "CONCURRENCY TEST PASSED"
            );

            System.out.println(
                "Successful withdrawals: " + successful
            );

            System.out.println(
                "Declined withdrawals: " + insufficient
            );

            System.out.println(
                "Final balance: " + updated.getBalance()
            );

        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}
