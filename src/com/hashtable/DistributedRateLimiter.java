package com.hashtable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DistributedRateLimiter {

    private final int maxTokens;
    private final long windowMillis;
    private final ConcurrentHashMap<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    public DistributedRateLimiter(int maxTokens, long windowMillis) {
        this.maxTokens    = maxTokens;
        this.windowMillis = windowMillis;
    }

    public String checkRateLimit(String clientId) {
        TokenBucket bucket = buckets.computeIfAbsent(clientId,
                id -> new TokenBucket(maxTokens, windowMillis));
        return bucket.tryConsume(clientId);
    }

    public Map<String, Object> getRateLimitStatus(String clientId) {
        TokenBucket bucket = buckets.get(clientId);
        if (bucket == null) {
            Map<String, Object> status = new LinkedHashMap<>();
            status.put("used",  0);
            status.put("limit", maxTokens);
            status.put("reset", (System.currentTimeMillis() + windowMillis) / 1000);
            return status;
        }
        return bucket.getStatus();
    }

    static class TokenBucket {
        private int  tokens;
        private long windowStart;
        private final int  max;
        private final long windowMs;

        TokenBucket(int max, long windowMs) {
            this.max         = max;
            this.windowMs    = windowMs;
            this.tokens      = max;
            this.windowStart = System.currentTimeMillis();
        }

        synchronized String tryConsume(String clientId) {
            refill();
            long resetAt = (windowStart + windowMs) / 1000;
            if (tokens > 0) {
                tokens--;
                return "checkRateLimit(\"" + clientId + "\") → Allowed ("
                        + tokens + " requests remaining)";
            }
            long retry = (windowStart + windowMs - System.currentTimeMillis()) / 1000;
            return "checkRateLimit(\"" + clientId + "\") → Denied "
                    + "(0 requests remaining, retry after " + retry + "s)";
        }

        synchronized Map<String, Object> getStatus() {
            refill();
            Map<String, Object> status = new LinkedHashMap<>();
            status.put("used",  max - tokens);
            status.put("limit", max);
            status.put("reset", (windowStart + windowMs) / 1000);
            return status;
        }

        private void refill() {
            if (System.currentTimeMillis() - windowStart >= windowMs) {
                tokens      = max;
                windowStart = System.currentTimeMillis();
            }
        }
    }

    public static void main(String[] args) {
        DistributedRateLimiter limiter = new DistributedRateLimiter(5, 10_000);

        System.out.println("=== Problem 6: Distributed Rate Limiter for API Gateway ===");
        for (int i = 0; i < 7; i++)
            System.out.println(limiter.checkRateLimit("abc123"));

        System.out.println("\ngetRateLimitStatus(\"abc123\") → "
                + limiter.getRateLimitStatus("abc123"));
    }
}