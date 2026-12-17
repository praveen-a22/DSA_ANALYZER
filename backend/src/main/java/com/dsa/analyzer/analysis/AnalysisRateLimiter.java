package com.dsa.analyzer.analysis;

import com.dsa.analyzer.common.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AnalysisRateLimiter {

    private static final int MAX_REQUESTS_PER_MINUTE = 5;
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

    public void checkRateLimit(Long userId) {
        if (userId == null) {
            return;
        }

        Bucket bucket = buckets.computeIfAbsent(userId, k -> createNewBucket());
        if (!bucket.tryConsume(1)) {
            throw new RateLimitExceededException(
                    String.format("AI Analysis rate limit exceeded: Maximum %d requests per minute. Please wait before requesting another analysis.",
                            MAX_REQUESTS_PER_MINUTE)
            );
        }

        // Cleanup stale records if map grows large
        if (buckets.size() > 5000) {
            buckets.clear();
        }
    }

    public void reset() {
        buckets.clear();
    }
}
