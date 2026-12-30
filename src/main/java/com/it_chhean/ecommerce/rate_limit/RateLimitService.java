package com.it_chhean.ecommerce.rate_limit;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.github.bucket4j.Bucket;

@Service
public class RateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final long capacity;
    private final Duration refillPeriod;

    public RateLimitService(
            @Value("${rate-limit.capacity:10}") long capacity,
            @Value("${rate-limit.refill-period:PT1M}") Duration refillPeriod
    ) {
        if (capacity < 1) {
            throw new IllegalArgumentException("rate-limit.capacity must be greater than zero");
        }
        if (refillPeriod.isZero() || refillPeriod.isNegative()) {
            throw new IllegalArgumentException("rate-limit.refill-period must be greater than zero");
        }
        this.capacity = capacity;
        this.refillPeriod = refillPeriod;
    }

    public Bucket resolveBucket(String key) {
        return buckets.computeIfAbsent(key, k -> newBucket());
    }

    public long getCapacity() {
        return capacity;
    }

    private Bucket newBucket() {
        return Bucket.builder()
                .addLimit(limit -> limit
                        .capacity(capacity)
                        .refillGreedy(capacity, refillPeriod))
                .build();
    }
}
