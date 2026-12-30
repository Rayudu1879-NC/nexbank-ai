package com.nexbank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long transactionId,
        Long accountId,
        String transferReferenceNumber,
        String entryType,
        BigDecimal amount,
        LocalDateTime createdAt
) {
}
