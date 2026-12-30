package com.nexbank.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRateLimiterTest {

    @Test
    void shouldAllowFiveLoginAttemptsAndBlockSixth() {

        LoginRateLimiter limiter = new LoginRateLimiter();

        String clientIp = "192.168.1.100";

        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.isAllowed(clientIp));
        }

        assertFalse(limiter.isAllowed(clientIp));
    }
}