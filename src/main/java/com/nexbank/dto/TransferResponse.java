package com.nexbank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        String referenceNumber,
        Long senderAccountId,
        Long receiverAccountId,
        BigDecimal amount,
        String status,
        LocalDateTime createdAt
) {
}
