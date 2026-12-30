package com.nexbank.dto;

import java.math.BigDecimal;

public record AccountResponse(
        Long accountId,
        String username,
        BigDecimal balance
) {
}
