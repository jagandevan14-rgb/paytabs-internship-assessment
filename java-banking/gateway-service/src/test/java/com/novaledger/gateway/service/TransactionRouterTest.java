package com.novaledger.gateway.service;

import com.novaledger.gateway.client.CoreBankingClient;
import com.novaledger.gateway.dto.DeclineRequest;
import com.novaledger.gateway.dto.TransactionRequest;
import com.novaledger.gateway.dto.TransactionResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionRouterTest {

    private CoreBankingClient client;
    private TransactionRouter router;

    private static final String CARD = "4111000000001001";
    private static final String PIN = "2468";

    @BeforeEach
    void setUp() {
        client = mock(CoreBankingClient.class);
        router = new TransactionRouter(client);

        when(client.recordDecline(any(DeclineRequest.class)))
            .thenAnswer(invocation -> {
                DeclineRequest request =
                    invocation.getArgument(0);

                return new TransactionResponse(
                    "decline-test-reference",
                    "FAILED",
                    request.respCode(),
                    "Transaction declined",
                    null
                );
            });
    }

    private TransactionResponse route(
            String card,
            String pin,
            String amount,
            String type) {

        return router.route(
            new TransactionRequest(
                card,
                pin,
                new BigDecimal(amount),
                type
            )
        );
    }

    @Test
    void validWithdrawalIsForwarded() {
        when(client.process(any(TransactionRequest.class)))
            .thenReturn(new TransactionResponse(
                "withdraw-test-reference",
                "SUCCESS",
                "00",
                "Withdrawal successful",
                new BigDecimal("4900.00")
            ));

        TransactionResponse result =
            route(CARD, PIN, "100", "withdraw");

        assertEquals("SUCCESS", result.status());
        assertEquals("00", result.respCode());

        verify(client).process(any(TransactionRequest.class));
        verify(client, never())
            .recordDecline(any(DeclineRequest.class));
    }

    @Test
    void validTopupIsForwarded() {
        when(client.process(any(TransactionRequest.class)))
            .thenReturn(new TransactionResponse(
                "topup-test-reference",
                "SUCCESS",
                "00",
                "Topup successful",
                new BigDecimal("5500.00")
            ));

        TransactionResponse result =
            route(CARD, PIN, "500", "topup");

        assertEquals("SUCCESS", result.status());

        verify(client).process(any(TransactionRequest.class));
    }

    @Test
    void unsupportedCardRangeRejected() {
        TransactionResponse result =
            route("5111000000001001", PIN, "100", "withdraw");

        assertEquals("FAILED", result.status());
        assertEquals("14", result.respCode());

        verify(client, never())
            .process(any(TransactionRequest.class));

        verify(client).recordDecline(any(DeclineRequest.class));
    }

    @Test
    void invalidCardFormatRejected() {
        TransactionResponse result =
            route("12345", PIN, "100", "withdraw");

        assertEquals("05", result.respCode());

        verify(client, never())
            .process(any(TransactionRequest.class));
    }

    @Test
    void invalidPinFormatRejected() {
        TransactionResponse result =
            route(CARD, "abc", "100", "withdraw");

        assertEquals("06", result.respCode());
    }

    @Test
    void unsupportedTransactionTypeRejected() {
        TransactionResponse result =
            route(CARD, PIN, "100", "transfer");

        assertEquals("12", result.respCode());
    }

    @Test
    void negativeAmountRejected() {
        TransactionResponse result =
            route(CARD, PIN, "-100", "topup");

        assertEquals("13", result.respCode());
    }

    @Test
    void zeroAmountRejected() {
        TransactionResponse result =
            route(CARD, PIN, "0", "withdraw");

        assertEquals("13", result.respCode());
    }

    @Test
    void excessiveAmountRejected() {
        TransactionResponse result =
            route(CARD, PIN, "1000001", "topup");

        assertEquals("13", result.respCode());
    }

    @Test
    void excessiveDecimalPrecisionRejected() {
        TransactionResponse result =
            route(CARD, PIN, "10.123", "topup");

        assertEquals("13", result.respCode());
    }

    @Test
    void backendUnavailableReturnsUnknownOutcome() {
        when(client.process(any(TransactionRequest.class)))
            .thenThrow(new ResourceAccessException(
                "Core service unavailable"
            ));

        TransactionResponse result =
            route(CARD, PIN, "100", "withdraw");

        assertEquals("UNKNOWN", result.status());
        assertEquals("91", result.respCode());

        verify(client, times(1))
            .process(any(TransactionRequest.class));
    }

    @Test
    void nullBackendResponseReturnsUnknownOutcome() {
        when(client.process(any(TransactionRequest.class)))
            .thenReturn(null);

        TransactionResponse result =
            route(CARD, PIN, "100", "withdraw");

        assertEquals("UNKNOWN", result.status());
        assertEquals("91", result.respCode());
    }

    @Test
    void declineAuditDoesNotContainFullCardNumber() {
        route("5111000000001001", PIN, "100", "withdraw");

        verify(client).recordDecline(argThat(request ->
            "1001".equals(request.lastFour())
            && "14".equals(request.respCode())
        ));
    }

    @Test
    void auditServiceUnavailableStillReturnsDecline() {
        when(client.recordDecline(any(DeclineRequest.class)))
            .thenThrow(new ResourceAccessException(
                "Audit service unavailable"
            ));

        TransactionResponse result =
            route("5111000000001001", PIN, "100", "withdraw");

        assertEquals("FAILED", result.status());
        assertEquals("14", result.respCode());
        assertNotNull(result.referenceId());
    }

    @Test
    void nullRequestRejected() {
        TransactionResponse result = router.route(null);

        assertEquals("FAILED", result.status());
        assertEquals("30", result.respCode());
    }
}
