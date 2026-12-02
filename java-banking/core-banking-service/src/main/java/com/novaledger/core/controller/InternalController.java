package com.novaledger.core.controller;

import com.novaledger.core.dto.AccountResponse;
import com.novaledger.core.dto.LoginRequest;
import com.novaledger.core.dto.HistoryResponse;
import com.novaledger.core.service.CustomerService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/internal")
public class InternalController {

    private final CustomerService customers;

    public InternalController(CustomerService customers) {
        this.customers = customers;
    }

    @PostMapping("/authenticate")
    public ResponseEntity<AccountResponse> authenticate(
            @RequestBody LoginRequest request) {

        return customers.authenticate(request)
            .map(ResponseEntity::ok)
            .orElseGet(() ->
                ResponseEntity.status(401).build()
            );
    }

    @GetMapping("/customers/{id}")
    public ResponseEntity<AccountResponse> account(
            @PathVariable Long id) {

        return customers.getAccount(id)
            .map(ResponseEntity::ok)
            .orElseGet(() ->
                ResponseEntity.notFound().build()
            );
    }

    @GetMapping("/customers/{id}/history")
    public ResponseEntity<List<HistoryResponse>> history(
            @PathVariable Long id) {

        if (customers.getAccount(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
            customers.getCustomerHistory(id)
        );
    }

    @GetMapping("/transactions")
    public List<HistoryResponse> allTransactions() {

        return customers.getAllTransactions();
    }
}
