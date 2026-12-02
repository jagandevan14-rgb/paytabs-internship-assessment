package com.novaledger.core.controller;

import com.novaledger.core.dto.DeclineRequest;
import com.novaledger.core.dto.TransactionResponse;
import com.novaledger.core.service.AuditService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal")
public class AuditController {

    private final AuditService audit;

    public AuditController(AuditService audit) {
        this.audit = audit;
    }

    @PostMapping("/declines")
    public TransactionResponse recordDecline(
            @RequestBody DeclineRequest request) {

        return audit.recordDecline(request);
    }
}
