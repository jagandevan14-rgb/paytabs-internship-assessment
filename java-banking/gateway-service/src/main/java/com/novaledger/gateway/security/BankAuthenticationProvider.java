package com.novaledger.gateway.security;

import com.novaledger.gateway.client.CustomerClient;
import com.novaledger.gateway.dto.AccountResponse;
import com.novaledger.gateway.dto.LoginRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class BankAuthenticationProvider
        implements AuthenticationProvider {

    private final CustomerClient customers;
    private final String adminUsername;
    private final String adminPasswordHash;

    private final BCryptPasswordEncoder encoder =
        new BCryptPasswordEncoder();

    public BankAuthenticationProvider(
            CustomerClient customers,
            @Value("${BANK_ADMIN_USERNAME:admin}")
            String adminUsername,
            @Value("${BANK_ADMIN_PASSWORD_HASH}")
            String adminPasswordHash) {

        this.customers = customers;
        this.adminUsername = adminUsername;
        if (adminPasswordHash == null ||
            !adminPasswordHash.matches(
                "\\$2[aby]\\$12\\$[./A-Za-z0-9]{53}"
            )) {
            throw new IllegalStateException(
                "Administrator BCrypt configuration is invalid"
            );
        }

        this.adminPasswordHash = adminPasswordHash;
    }

    @Override
    public Authentication authenticate(
            Authentication authentication) {

        String username = authentication.getName();

        if (authentication.getCredentials() == null) {
            throw new BadCredentialsException(
                "Invalid credentials"
            );
        }

        String password =
            authentication.getCredentials().toString();

        if (adminUsername.equals(username)) {

            if (!encoder.matches(
                    password, adminPasswordHash)) {

                throw new BadCredentialsException(
                    "Invalid credentials"
                );
            }

            BankPrincipal principal =
                new BankPrincipal(
                    null,
                    "Super Admin",
                    "ADMIN"
                );

            return authenticated(principal, "ROLE_ADMIN");
        }

        if (!username.matches("[0-9]{16}")
                || !password.matches("[0-9]{4}")) {

            throw new BadCredentialsException(
                "Invalid credentials"
            );
        }

        AccountResponse account;

        try {

            account = customers.authenticate(
                new LoginRequest(username, password)
            ).orElseThrow(() ->
                new BadCredentialsException(
                    "Invalid credentials"
                )
            );

        } catch (RestClientException exception) {

            throw new AuthenticationServiceException(
                "Authentication service unavailable"
            );
        }

        BankPrincipal principal =
            new BankPrincipal(
                account.customerId(),
                account.holderName(),
                "CUSTOMER"
            );

        return authenticated(principal, "ROLE_CUSTOMER");
    }

    private Authentication authenticated(
            BankPrincipal principal,
            String authority) {

        return new UsernamePasswordAuthenticationToken(
            principal,
            null,
            List.of(
                new SimpleGrantedAuthority(authority)
            )
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {

        return UsernamePasswordAuthenticationToken.class
            .isAssignableFrom(authentication);
    }
}
