package com.novaledger.core.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transaction_ledger")
public class TransactionRecord {

    @Id
    private String referenceId;

    private Long cardId;
    private String maskedCard;
    private String type;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    private String status;
    private String reason;
    private Instant timestamp;

    protected TransactionRecord() {}

    public TransactionRecord(Long cardId,
                             String maskedCard,
                             String type,
                             BigDecimal amount,
                             String status,
                             String reason) {
        this.referenceId = UUID.randomUUID().toString();
        this.cardId = cardId;
        this.maskedCard = maskedCard;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.reason = reason;
        this.timestamp = Instant.now();
    }

    public String getReferenceId() { return referenceId; }
    public Long getCardId() { return cardId; }
    public String getMaskedCard() { return maskedCard; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getReason() { return reason; }
    public Instant getTimestamp() { return timestamp; }
}
