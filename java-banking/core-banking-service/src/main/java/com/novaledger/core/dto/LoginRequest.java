package com.novaledger.core.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LoginRequest(
    @JsonProperty("card_number") String cardNumber,
    String pin
) {}
