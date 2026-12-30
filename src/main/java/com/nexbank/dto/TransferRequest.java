
package com.nexbank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(

        @NotNull(message = "Sender account ID is required")
        @Positive(message = "Sender account ID must be positive")
        Long senderAccountId,

        @NotNull(message = "Receiver account ID is required")
        @Positive(message = "Receiver account ID must be positive")
        Long receiverAccountId,

        @NotNull(message = "Transfer amount is required")
        @DecimalMin(
                value = "0.01",
                message = "Transfer amount must be at least 0.01"
        )
        @Digits(
                integer = 12,
                fraction = 2,
                message = "Transfer amount must have at most 2 decimal places"
        )
        BigDecimal amount,

        @NotBlank(message = "Idempotency key is required")
        @Size(
                max = 100,
                message = "Idempotency key cannot exceed 100 characters"
        )
        String idempotencyKey

) {}
