package com.novaledger.core.dto;

import java.math.BigDecimal;

public record AccountResponse(
    Long customerId,
    String holderName,
    String maskedCard,
    BigDecimal balance
) {}
