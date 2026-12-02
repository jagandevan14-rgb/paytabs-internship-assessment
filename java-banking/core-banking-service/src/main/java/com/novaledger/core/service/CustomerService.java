package com.novaledger.core.service;

import com.novaledger.core.dto.AccountResponse;
import com.novaledger.core.dto.LoginRequest;
import com.novaledger.core.dto.HistoryResponse;
import com.novaledger.core.model.Card;
import com.novaledger.core.model.TransactionRecord;
import com.novaledger.core.repository.CardRepository;
import com.novaledger.core.repository.TransactionRepository;
import com.novaledger.core.security.CryptoService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CardRepository cards;
    private final TransactionRepository ledger;
    private final CryptoService crypto;

    public CustomerService(
            CardRepository cards,
            TransactionRepository ledger,
            CryptoService crypto) {

        this.cards = cards;
        this.ledger = ledger;
        this.crypto = crypto;
    }

    public Optional<AccountResponse> authenticate(
            LoginRequest request) {

        if (request == null
                || request.cardNumber() == null
                || !request.cardNumber().matches("[0-9]{16}")
                || request.pin() == null
                || !request.pin().matches("[0-9]{4}")) {

            return Optional.empty();
        }

        String token = crypto.cardToken(
            request.cardNumber()
        );

        return cards.findByCardToken(token)
            .filter(Card::isActive)
            .filter(card -> crypto.verifyPin(
                request.pin(),
                card.getPinHash()
            ))
            .map(this::toAccount);
    }

    public Optional<AccountResponse> getAccount(
            Long customerId) {

        return cards.findById(customerId)
            .filter(Card::isActive)
            .map(this::toAccount);
    }

    public List<HistoryResponse> getCustomerHistory(
            Long customerId) {

        return ledger
            .findByCardIdOrderByTimestampDesc(customerId)
            .stream()
            .map(this::toHistory)
            .toList();
    }

    public List<HistoryResponse> getAllTransactions() {

        return ledger.findAllByOrderByTimestampDesc()
            .stream()
            .map(this::toHistory)
            .toList();
    }

    private AccountResponse toAccount(Card card) {

        return new AccountResponse(
            card.getId(),
            card.getHolderName(),
            "**** **** **** " + card.getLastFour(),
            card.getBalance()
        );
    }

    private HistoryResponse toHistory(
            TransactionRecord record) {

        return new HistoryResponse(
            record.getReferenceId(),
            record.getMaskedCard(),
            record.getType(),
            record.getAmount(),
            record.getStatus(),
            record.getReason(),
            record.getTimestamp()
        );
    }
}
