package com.dsa.analyzer.submission;

import com.dsa.analyzer.common.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SubmissionRateLimiter {

    private static final int MAX_REQUESTS_PER_MINUTE = 10;
    private final Map<Long, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(MAX_REQUESTS_PER_MINUTE)
                .refillIntervally(MAX_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Checks and consumes one submission token for the given user.
     * Throws RateLimitExceededException if user exceeds the 10 submissions/minute limit.
     */
    public void checkRateLimit(Long userId) {
        if (userId == null) {
            return;
        }

        Bucket bucket = buckets.computeIfAbsent(userId, k -> createNewBucket());
        if (!bucket.tryConsume(1)) {
            throw new RateLimitExceededException(
                    String.format("Rate limit exceeded: Maximum %d submissions per minute. Please wait before submitting again.",
                            MAX_REQUESTS_PER_MINUTE)
            );
        }

        // Opportunistic cleanup of idle buckets if map grows large
        if (buckets.size() > 10_000) {
            buckets.clear();
        }
    }

    /**
     * Clears all rate limiting records (useful for test resets).
     */
    public void reset() {
        buckets.clear();
    }
}
