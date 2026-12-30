
package com.nexbank.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class LoginRateLimiter {

    private final ConcurrentMap<String, Bucket> buckets =
            new ConcurrentHashMap<>();

    public boolean isAllowed(String clientIp) {

        Bucket bucket = buckets.computeIfAbsent(
                clientIp,
                ip -> createBucket()
        );

        return bucket.tryConsume(1);
    }

    private Bucket createBucket() {

        Bandwidth limit = Bandwidth.classic(
                5,
                Refill.intervally(5, Duration.ofMinutes(1))
        );

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
