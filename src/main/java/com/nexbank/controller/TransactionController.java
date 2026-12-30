package com.nexbank.controller;

import com.nexbank.dto.TransactionResponse;
import com.nexbank.dto.TransferRequest;
import com.nexbank.dto.TransferResponse;
import com.nexbank.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfers")
    public TransferResponse transfer(
            @Valid @RequestBody TransferRequest request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            org.springframework.security.oauth2.jwt.Jwt jwt) {

        Long customerId = jwt.getClaim("customerId");

        return transactionService.transfer(request, customerId);
    }

    @GetMapping("/transactions/{accountId}")
    public List<TransactionResponse> getTransactionHistory(
            @PathVariable Long accountId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            org.springframework.security.oauth2.jwt.Jwt jwt) {

        Long customerId = jwt.getClaim("customerId");

        return transactionService.getTransactionHistory(
                accountId, customerId);
    }
}