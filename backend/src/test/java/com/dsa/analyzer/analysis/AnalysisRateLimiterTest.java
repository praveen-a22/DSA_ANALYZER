package com.dsa.analyzer.analysis;

import com.dsa.analyzer.common.exception.RateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnalysisRateLimiterTest {

    private AnalysisRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new AnalysisRateLimiter();
    }

    @Test
    void shouldAllowUpToFiveAnalysesPerMinute() {
        Long userId = 42L;
        for (int i = 0; i < 5; i++) {
            rateLimiter.checkRateLimit(userId);
        }

        // 6th call within the window should fail
        assertThatThrownBy(() -> rateLimiter.checkRateLimit(userId))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("AI Analysis rate limit exceeded");
    }

    @Test
    void shouldTrackUsersSeparately() {
        Long user1 = 1L;
        Long user2 = 2L;

        for (int i = 0; i < 5; i++) {
            rateLimiter.checkRateLimit(user1);
        }

        assertThatThrownBy(() -> rateLimiter.checkRateLimit(user1))
                .isInstanceOf(RateLimitExceededException.class);

        // user2 is unhindered
        rateLimiter.checkRateLimit(user2);
    }
}
