package com.novaledger.core.service;

import com.novaledger.core.dto.DeclineRequest;
import com.novaledger.core.dto.TransactionResponse;
import com.novaledger.core.model.TransactionRecord;
import com.novaledger.core.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class AuditService {

    private final TransactionRepository ledger;

    public AuditService(TransactionRepository ledger) {
        this.ledger = ledger;
    }

    @Transactional
    public TransactionResponse recordDecline(
            DeclineRequest request) {

        String lastFour = request.lastFour();

        String maskedCard =
            lastFour != null && lastFour.matches("[0-9]{4}")
                ? "**** **** **** " + lastFour
                : "UNKNOWN";

        String type = request.type() == null
            ? "UNKNOWN"
            : request.type().trim().toLowerCase(Locale.ROOT);

        if (!type.equals("withdraw") && !type.equals("topup")) {
            type = "UNKNOWN";
        }

        BigDecimal amount = request.amount();

        if (amount != null &&
                (amount.abs().compareTo(
                    new BigDecimal("1000000.00")) > 0
                || amount.stripTrailingZeros().scale() > 2)) {

            amount = null;
        }

        String code = request.respCode() == null
            ? "30" : request.respCode();

        String reason = switch (code) {
            case "05" -> "Invalid card number";
            case "06" -> "Invalid PIN format";
            case "12" -> "Unsupported transaction type";
            case "13" -> "Invalid transaction amount";
            case "14" -> "Card range not supported";
            default -> "Invalid request";
        };

        if (!java.util.Set.of(
                "05", "06", "12", "13", "14", "30")
                .contains(code)) {
            code = "30";
        }

        TransactionRecord record = new TransactionRecord(
            null,
            maskedCard,
            type,
            amount,
            "FAILED",
            reason
        );

        ledger.save(record);

        return new TransactionResponse(
            record.getReferenceId(),
            "FAILED",
            code,
            reason,
            null
        );
    }
}
