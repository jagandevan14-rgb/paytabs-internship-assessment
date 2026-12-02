package com.novaledger.gateway.security;

import java.io.Serializable;
import java.security.Principal;

public record BankPrincipal(
    Long customerId,
    String displayName,
    String role
) implements Principal, Serializable {

    @Override
    public String getName() {
        return customerId == null
            ? "admin"
            : "customer-" + customerId;
    }
}
