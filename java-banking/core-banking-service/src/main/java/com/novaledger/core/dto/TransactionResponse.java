package com.novaledger.core.dto;

import java.math.BigDecimal;

public record TransactionResponse(
    String referenceId,
    String status,
    String respCode,
    String message,
    BigDecimal balance
) {}
