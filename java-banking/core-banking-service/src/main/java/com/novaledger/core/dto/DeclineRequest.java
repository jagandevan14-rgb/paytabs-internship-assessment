package com.novaledger.core.dto;

import java.math.BigDecimal;

public record DeclineRequest(
    String lastFour,
    String type,
    BigDecimal amount,
    String respCode
) {}
