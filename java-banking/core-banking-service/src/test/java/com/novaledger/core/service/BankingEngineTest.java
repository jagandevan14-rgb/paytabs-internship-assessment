package com.novaledger.core.service;

import com.novaledger.core.dto.TransactionRequest;
import com.novaledger.core.dto.TransactionResponse;
import com.novaledger.core.model.Card;
import com.novaledger.core.model.TransactionRecord;
import com.novaledger.core.repository.CardRepository;
import com.novaledger.core.repository.TransactionRepository;
import com.novaledger.core.security.CryptoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BankingEngineTest {

    private CardRepository cards;
    private TransactionRepository ledger;
    private CryptoService crypto;
    private BankingEngine engine;
    private Card card;

    private static final String CARD = "4111000000001001";
    private static final String PIN = "2468";

    @BeforeEach
    void setUp() {
        cards = mock(CardRepository.class);
        ledger = mock(TransactionRepository.class);

        crypto = new CryptoService(
            "novaledger-test-secret-not-for-production"
        );

        engine = new BankingEngine(cards, ledger, crypto);

        card = new Card(
            crypto.cardToken(CARD),
            "1001",
            "Test Customer",
            crypto.hashPin(PIN),
            new BigDecimal("5000.00")
        );

        when(cards.findForUpdate(crypto.cardToken(CARD)))
            .thenReturn(Optional.of(card));

        when(ledger.save(any(TransactionRecord.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private TransactionResponse transact(
            String number,
            String pin,
            String amount,
            String type) {

        return engine.process(
            new TransactionRequest(
                number,
                pin,
                new BigDecimal(amount),
                type
            )
        );
    }

    @Test
    void validWithdrawal() {
        TransactionResponse result =
            transact(CARD, PIN, "500", "withdraw");

        assertEquals("SUCCESS", result.status());
        assertEquals("00", result.respCode());

        assertEquals(
            0,
            card.getBalance().compareTo(
                new BigDecimal("4500.00")
            )
        );

        verify(ledger).save(any(TransactionRecord.class));
    }

    @Test
    void validTopup() {
        TransactionResponse result =
            transact(CARD, PIN, "500", "topup");

        assertEquals("SUCCESS", result.status());
        assertEquals("00", result.respCode());

        assertEquals(
            0,
            card.getBalance().compareTo(
                new BigDecimal("5500.00")
            )
        );
    }

    @Test
    void invalidCard() {
        TransactionResponse result =
            transact(
                "4999999999999999",
                PIN,
                "100",
                "withdraw"
            );

        assertEquals("FAILED", result.status());
        assertEquals("05", result.respCode());
    }

    @Test
    void invalidPin() {
        TransactionResponse result =
            transact(CARD, "9999", "100", "withdraw");

        assertEquals("FAILED", result.status());
        assertEquals("06", result.respCode());

        verify(cards, never()).save(any(Card.class));
    }

    @Test
    void unsupportedCardRange() {
        TransactionResponse result =
            transact(
                "5111000000001001",
                PIN,
                "100",
                "withdraw"
            );

        assertEquals("FAILED", result.status());
        assertEquals("14", result.respCode());
    }

    @Test
    void insufficientBalance() {
        TransactionResponse result =
            transact(CARD, PIN, "6000", "withdraw");

        assertEquals("FAILED", result.status());
        assertEquals("99", result.respCode());

        assertEquals(
            0,
            card.getBalance().compareTo(
                new BigDecimal("5000.00")
            )
        );
    }

    @Test
    void unsupportedTransactionType() {
        TransactionResponse result =
            transact(CARD, PIN, "100", "transfer");

        assertEquals("FAILED", result.status());
        assertEquals("12", result.respCode());
    }

    @Test
    void negativeAmountRejected() {
        TransactionResponse result =
            transact(CARD, PIN, "-100", "topup");

        assertEquals("FAILED", result.status());
        assertEquals("13", result.respCode());
    }

    @Test
    void zeroAmountRejected() {
        TransactionResponse result =
            transact(CARD, PIN, "0", "withdraw");

        assertEquals("FAILED", result.status());
        assertEquals("13", result.respCode());
    }

    @Test
    void excessiveDecimalPrecisionRejected() {
        TransactionResponse result =
            transact(CARD, PIN, "100.123", "topup");

        assertEquals("FAILED", result.status());
        assertEquals("13", result.respCode());
    }

    @Test
    void fullBalanceWithdrawal() {
        TransactionResponse result =
            transact(CARD, PIN, "5000", "withdraw");

        assertEquals("SUCCESS", result.status());

        assertEquals(
            0,
            card.getBalance().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void failedTransactionIsRecorded() {
        transact(CARD, "9999", "100", "withdraw");

        verify(ledger).save(any(TransactionRecord.class));
        verify(cards, never()).save(any(Card.class));
    }
}
