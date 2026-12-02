package com.novaledger.gateway.controller;

import com.novaledger.gateway.client.CustomerClient;
import com.novaledger.gateway.dto.HistoryResponse;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CustomerClient customers;

    public AdminController(CustomerClient customers) {
        this.customers = customers;
    }

    @GetMapping("/transactions")
    public List<HistoryResponse> transactions() {
        return customers.getAllTransactions();
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {

        List<HistoryResponse> records =
            customers.getAllTransactions();

        long successful = records.stream()
            .filter(t -> "SUCCESS".equals(t.status()))
            .count();

        long failed = records.stream()
            .filter(t -> "FAILED".equals(t.status()))
            .count();

        BigDecimal volume = records.stream()
            .filter(t -> "SUCCESS".equals(t.status()))
            .map(HistoryResponse::amount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        double successRate = records.isEmpty()
            ? 0.0
            : successful * 100.0 / records.size();

        return Map.of(
            "totalTransactions", records.size(),
            "successfulTransactions", successful,
            "failedTransactions", failed,
            "transactionVolume", volume,
            "successRate", successRate
        );
    }
}
