package com.novaledger.gateway.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record HistoryResponse(
    String referenceId,
    String maskedCard,
    String type,
    BigDecimal amount,
    String status,
    String reason,
    Instant timestamp
) {}
