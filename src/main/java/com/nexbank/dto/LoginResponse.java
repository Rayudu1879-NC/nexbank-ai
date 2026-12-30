package com.nexbank.dto;

import java.math.BigDecimal;

public record LoginResponse(
        Long accountId,
        String username,
        BigDecimal balance,
        String accessToken,
        String tokenType,
        long expiresIn

) {
}
