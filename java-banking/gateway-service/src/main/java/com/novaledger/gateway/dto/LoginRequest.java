package com.novaledger.gateway.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LoginRequest(
    @JsonProperty("card_number") String cardNumber,
    String pin
) {}
