package com.novaledger.gateway.controller;

import com.novaledger.gateway.security.BankPrincipal;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
            "headerName", token.getHeaderName(),
            "parameterName", token.getParameterName(),
            "token", token.getToken()
        );
    }

    @GetMapping("/me")
    public BankPrincipal currentUser(
            @AuthenticationPrincipal BankPrincipal principal) {

        return principal;
    }
}
