package com.novaledger.core.service;

import com.novaledger.core.dto.*;
import com.novaledger.core.model.*;
import com.novaledger.core.repository.*;
import com.novaledger.core.security.CryptoService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class BankingEngine {

    private final CardRepository cards;
    private final TransactionRepository ledger;
    private final CryptoService crypto;

    public BankingEngine(CardRepository cards,
                         TransactionRepository ledger,
                         CryptoService crypto) {
        this.cards = cards;
        this.ledger = ledger;
        this.crypto = crypto;
    }

    @Transactional
    public TransactionResponse process(TransactionRequest request) {

        String number = request.cardNumber();
        String pin = request.pin();
        BigDecimal amount = request.amount();

        String type = request.type() == null
            ? ""
            : request.type().trim().toLowerCase(Locale.ROOT);

        if (number == null || !number.matches("[0-9]{16}")) {
            return decline(null, "Unknown", type,
                amount, "05", "Invalid card number");
        }

        String masked = "**** **** **** " + number.substring(12);

        if (!number.startsWith("4")) {
            return decline(null, masked, type,
                amount, "14", "Card range not supported");
        }

        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(
                    new BigDecimal("1000000.00")) > 0) {
            return decline(null, masked, type,
                amount, "13", "Invalid amount");
        }

        if (!type.equals("withdraw") && !type.equals("topup")) {
            return decline(null, masked, type,
                amount, "12", "Invalid transaction type");
        }

        Card card = cards.findForUpdate(
            crypto.cardToken(number)).orElse(null);

        if (card == null) {
            return decline(null, masked, type,
                amount, "05", "Invalid card");
        }

        if (!card.isActive()) {
            return decline(card.getId(), masked, type,
                amount, "62", "Card is blocked");
        }

        if (pin == null || !pin.matches("[0-9]{4}")
                || !crypto.verifyPin(pin, card.getPinHash())) {
            return decline(card.getId(), masked, type,
                amount, "06", "Invalid PIN");
        }

        BigDecimal balance = card.getBalance();

        if (type.equals("withdraw")) {

            if (balance.compareTo(amount) < 0) {
                return decline(card.getId(), masked, type,
                    amount, "99", "Insufficient balance");
            }

            balance = balance.subtract(amount);

        } else {

            balance = balance.add(amount);

            if (balance.compareTo(
                    new BigDecimal("99999999999999999.99")) > 0) {
                return decline(card.getId(), masked, type,
                    amount, "13", "Balance limit exceeded");
            }
        }

        card.setBalance(balance);
        cards.save(card);

        TransactionRecord record = new TransactionRecord(
            card.getId(),
            masked,
            type,
            amount,
            "SUCCESS",
            "Transaction completed"
        );

        ledger.save(record);

        return new TransactionResponse(
            record.getReferenceId(),
            "SUCCESS",
            "00",
            "Transaction completed",
            balance
        );
    }

    private TransactionResponse decline(
            Long cardId,
            String masked,
            String type,
            BigDecimal amount,
            String code,
            String reason) {

        BigDecimal safeAmount = amount;

        if (amount != null &&
                (amount.abs().compareTo(
                    new BigDecimal("1000000.00")) > 0
                 || amount.stripTrailingZeros().scale() > 2)) {
            safeAmount = null;
        }

        String safeType =
            type.equals("withdraw") || type.equals("topup")
            ? type : "UNKNOWN";

        TransactionRecord record = new TransactionRecord(
            cardId,
            masked,
            safeType,
            safeAmount,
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
