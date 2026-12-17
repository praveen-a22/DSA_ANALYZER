package com.dsa.analyzer.auth;

import com.dsa.analyzer.common.exception.RateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthRateLimiterTest {

    private AuthRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new AuthRateLimiter();
    }

    @Test
    void shouldAllowUpToTenAuthRequestsPerMinute() {
        String ip = "192.168.1.50";
        for (int i = 0; i < 10; i++) {
            rateLimiter.checkRateLimit(ip);
        }

        // 11th request from same IP should throw RateLimitExceededException
        assertThatThrownBy(() -> rateLimiter.checkRateLimit(ip))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("Rate limit exceeded");
    }

    @Test
    void shouldTrackDifferentIPsIndependently() {
        String ip1 = "10.0.0.1";
        String ip2 = "10.0.0.2";

        for (int i = 0; i < 10; i++) {
            rateLimiter.checkRateLimit(ip1);
        }

        // ip1 blocked
        assertThatThrownBy(() -> rateLimiter.checkRateLimit(ip1))
                .isInstanceOf(RateLimitExceededException.class);

        // ip2 allowed
        rateLimiter.checkRateLimit(ip2);
    }
}
