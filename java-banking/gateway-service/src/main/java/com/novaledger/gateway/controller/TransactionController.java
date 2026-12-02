package com.novaledger.gateway.controller;

import com.novaledger.gateway.dto.TransactionRequest;
import com.novaledger.gateway.dto.TransactionResponse;
import com.novaledger.gateway.service.TransactionRouter;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class TransactionController {

    private final TransactionRouter router;

    public TransactionController(TransactionRouter router) {
        this.router = router;
    }

    @PostMapping("/transaction")
    public TransactionResponse transaction(
            @RequestBody TransactionRequest request) {

        return router.route(request);
    }

    @GetMapping("/health")
    public Map<String, String> health() {

        return Map.of(
            "service", "NovaLedger Gateway",
            "status", "UP",
            "version", "1.0.0"
        );
    }
}
