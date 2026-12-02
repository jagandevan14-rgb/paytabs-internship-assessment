package com.novaledger.core.controller;

import com.novaledger.core.dto.*;
import com.novaledger.core.service.BankingEngine;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class BankingController {

    private final BankingEngine engine;

    public BankingController(BankingEngine engine) {
        this.engine = engine;
    }

    @PostMapping("/process")
    public TransactionResponse process(
            @RequestBody TransactionRequest request) {

        return engine.process(request);
    }

    @GetMapping("/health")
    public Map<String, String> health() {

        return Map.of(
            "service", "NovaLedger Core Banking",
            "status", "UP",
            "version", "1.0.0"
        );
    }
}
