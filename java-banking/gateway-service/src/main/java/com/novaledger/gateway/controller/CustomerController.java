package com.novaledger.gateway.controller;

import com.novaledger.gateway.client.CustomerClient;
import com.novaledger.gateway.dto.*;
import com.novaledger.gateway.security.BankPrincipal;
import com.novaledger.gateway.service.TransactionRouter;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerClient customers;
    private final TransactionRouter router;

    public CustomerController(
            CustomerClient customers,
            TransactionRouter router) {

        this.customers = customers;
        this.router = router;
    }

    @GetMapping("/account")
    public AccountResponse account(
            @AuthenticationPrincipal BankPrincipal principal) {

        return customers.getAccount(principal.customerId());
    }

    @GetMapping("/history")
    public List<HistoryResponse> history(
            @AuthenticationPrincipal BankPrincipal principal) {

        return customers.getHistory(principal.customerId());
    }

    @PostMapping("/topup")
    public ResponseEntity<?> topup(
            @AuthenticationPrincipal BankPrincipal principal,
            @RequestBody TransactionRequest request) {

        var account = customers.authenticate(
            new LoginRequest(
                request.cardNumber(),
                request.pin()
            )
        );

        if (account.isEmpty()
                || !principal.customerId().equals(
                    account.get().customerId())) {

            return ResponseEntity.status(403).body(
                Map.of(
                    "status", "FAILED",
                    "message", "Account verification failed"
                )
            );
        }

        TransactionRequest topupRequest =
            new TransactionRequest(
                request.cardNumber(),
                request.pin(),
                request.amount(),
                "topup"
            );

        return ResponseEntity.ok(
            router.route(topupRequest)
        );
    }
}
