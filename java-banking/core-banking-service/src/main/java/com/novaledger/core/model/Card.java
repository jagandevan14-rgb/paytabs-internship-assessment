package com.novaledger.core.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bank_cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String cardToken;

    @Column(nullable = false, length = 4)
    private String lastFour;

    @Column(nullable = false)
    private String holderName;

    @Column(nullable = false, length = 64)
    private String pinHash;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false)
    private boolean active;

    @Version
    private Long version;

    protected Card() {}

    public Card(String cardToken, String lastFour,
                String holderName, String pinHash,
                BigDecimal balance) {
        this.cardToken = cardToken;
        this.lastFour = lastFour;
        this.holderName = holderName;
        this.pinHash = pinHash;
        this.balance = balance;
        this.active = true;
    }

    public Long getId() { return id; }
    public String getCardToken() { return cardToken; }
    public String getLastFour() { return lastFour; }
    public String getHolderName() { return holderName; }
    public String getPinHash() { return pinHash; }
    public BigDecimal getBalance() { return balance; }
    public boolean isActive() { return active; }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
