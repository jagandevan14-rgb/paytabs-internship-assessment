package com.novaledger.gateway.service;

import com.novaledger.gateway.client.CoreBankingClient;
import com.novaledger.gateway.dto.TransactionRequest;
import com.novaledger.gateway.dto.TransactionResponse;
import com.novaledger.gateway.dto.DeclineRequest;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

@Service
public class TransactionRouter {

    private final CoreBankingClient coreClient;

    private static final Logger log =
        LoggerFactory.getLogger(TransactionRouter.class);

    private static final BigDecimal MAX_AMOUNT =
        new BigDecimal("1000000.00");

    public TransactionRouter(CoreBankingClient coreClient) {
        this.coreClient = coreClient;
    }

    public TransactionResponse route(TransactionRequest request) {

        if (request == null) {
            return decline(null, "30", "Invalid request");
        }

        String card = request.cardNumber();

        if (card == null || !card.matches("[0-9]{16}")) {
            return decline(request, "05", "Invalid card number");
        }

        if (!card.startsWith("4")) {
            return decline(request, "14", "Card range not supported");
        }

        BigDecimal amount = request.amount();

        if (amount == null
                || amount.signum() <= 0
                || amount.compareTo(MAX_AMOUNT) > 0
                || amount.stripTrailingZeros().scale() > 2) {

            return decline(request, "13",
                "Invalid transaction amount");
        }

        if (request.pin() == null
                || !request.pin().matches("[0-9]{4}")) {

            return decline(request, "06", "Invalid PIN format");
        }

        String type = request.type() == null
            ? ""
            : request.type().trim().toLowerCase(Locale.ROOT);

        if (!type.equals("withdraw") && !type.equals("topup")) {
            return decline(request, "12",
                "Unsupported transaction type");
        }

        TransactionRequest validatedRequest =
            new TransactionRequest(
                card, request.pin(), amount, type
            );

        try {

            TransactionResponse response =
                coreClient.process(validatedRequest);

            return response == null
                ? unknownOutcome()
                : response;

        } catch (RestClientException exception) {

            log.warn("Core transaction response unavailable");

            return unknownOutcome();
        }
    }

    private TransactionResponse decline(
            TransactionRequest request,
            String code,
            String message) {

        String lastFour = null;
        String type = null;
        BigDecimal amount = null;

        if (request != null) {

            String card = request.cardNumber();

            if (card != null && card.matches("[0-9]{16}")) {
                lastFour = card.substring(12);
            }

            type = request.type() == null
                ? "UNKNOWN"
                : request.type().trim().toLowerCase(Locale.ROOT);

            if (!type.equals("withdraw") && !type.equals("topup")) {
                type = "UNKNOWN";
            }

            amount = request.amount();

            if (amount != null &&
                    (amount.abs().compareTo(MAX_AMOUNT) > 0
                    || amount.stripTrailingZeros().scale() > 2)) {
                amount = null;
            }
        }

        try {

            TransactionResponse recorded =
                coreClient.recordDecline(
                    new DeclineRequest(
                        lastFour, type, amount, code
                    )
                );

            if (recorded != null) {
                return recorded;
            }

        } catch (RestClientException exception) {
            // Never log card numbers, PINs or request bodies.
        }

        String reference = UUID.randomUUID().toString();

        log.warn(
            "Decline audit unconfirmed: reference={}, code={}",
            reference, code
        );

        return new TransactionResponse(
            reference,
            "FAILED",
            code,
            message,
            null
        );
    }

    private TransactionResponse unknownOutcome() {

        return new TransactionResponse(
            UUID.randomUUID().toString(),
            "UNKNOWN",
            "91",
            "Transaction outcome uncertain. Verify before retrying.",
            null
        );
    }
}
