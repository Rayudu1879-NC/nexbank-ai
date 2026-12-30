package com.nexbank.controller;

import com.nexbank.dto.AccountResponse;
import com.nexbank.dto.LoginRequest;
import com.nexbank.dto.RegisterRequest;
import com.nexbank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.nexbank.dto.LoginResponse;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Register
    @PostMapping("/register")
    public AccountResponse register(
            @Valid @RequestBody RegisterRequest request) {

        return accountService.register(request);
    }

    // Login
    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return accountService.login(request);
    }

    // Get account details
    @GetMapping("/{accountId}")
    public AccountResponse getAccount(
            @PathVariable Long accountId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            org.springframework.security.oauth2.jwt.Jwt jwt) {

        Long customerId = jwt.getClaim("customerId");

        return accountService.getAccount(accountId, customerId);
    }

    // Get balance
    @GetMapping("/{accountId}/balance")
    public BigDecimal getBalance(
            @PathVariable Long accountId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            org.springframework.security.oauth2.jwt.Jwt jwt) {

        Long customerId = jwt.getClaim("customerId");

        return accountService.getBalance(accountId, customerId);
    }
}
