package com.dsa.analyzer.auth;

import com.dsa.analyzer.common.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AuthRateLimiter {

    private static final int MAX_REQUESTS_PER_MINUTE = 10;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(MAX_REQUESTS_PER_MINUTE)
                .refillIntervally(MAX_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    public void checkRateLimit(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank()) {
            return;
        }

        Bucket bucket = buckets.computeIfAbsent(ipAddress, k -> createNewBucket());
        if (!bucket.tryConsume(1)) {
            throw new RateLimitExceededException(
                    "Rate limit exceeded: Maximum " + MAX_REQUESTS_PER_MINUTE + " authentication attempts per minute. Please try again later."
            );
        }

        // Periodic cleanup if map grows too large
        if (buckets.size() > 10_000) {
            buckets.clear();
        }
    }

    public void reset() {
        buckets.clear();
    }
}
