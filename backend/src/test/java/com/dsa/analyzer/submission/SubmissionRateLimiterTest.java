package com.dsa.analyzer.submission;

import com.dsa.analyzer.common.exception.RateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubmissionRateLimiterTest {

    private SubmissionRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new SubmissionRateLimiter();
    }

    @Test
    void shouldAllowUpToTenSubmissionsPerMinute() {
        Long userId = 100L;
        for (int i = 0; i < 10; i++) {
            rateLimiter.checkRateLimit(userId);
        }

        // 11th request should throw
        assertThatThrownBy(() -> rateLimiter.checkRateLimit(userId))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("Rate limit exceeded");
    }

    @Test
    void shouldTrackDifferentUsersIndependently() {
        Long user1 = 1L;
        Long user2 = 2L;

        for (int i = 0; i < 10; i++) {
            rateLimiter.checkRateLimit(user1);
        }

        // user1 is blocked
        assertThatThrownBy(() -> rateLimiter.checkRateLimit(user1))
                .isInstanceOf(RateLimitExceededException.class);

        // user2 is still allowed
        rateLimiter.checkRateLimit(user2);
    }
}
