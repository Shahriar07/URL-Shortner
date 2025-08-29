package com.example.urlshortener.service;

import java.util.concurrent.ConcurrentHashMap;

/** Simple in-memory token bucket rate limiter (not distributed). */
public class RateLimiter {
    private static class Bucket {
        double tokens;
        long lastRefillNanos;
        Bucket(double tokens, long lastRefillNanos) {
            this.tokens = tokens; this.lastRefillNanos = lastRefillNanos;
        }
    }

    private final int capacity;
    private final double refillPerSecond; // tokens per second
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimiter(int capacity, int refillPerMinute) {
        this.capacity = capacity;
        this.refillPerSecond = refillPerMinute / 60.0;
    }

    public boolean tryConsume(String key) {
        long now = System.nanoTime();
        Bucket b = buckets.computeIfAbsent(key, k -> new Bucket(capacity, now));
        synchronized (b) {
            double elapsedSeconds = (now - b.lastRefillNanos) / 1_000_000_000.0;
            if (elapsedSeconds > 0) {
                double refill = elapsedSeconds * refillPerSecond;
                b.tokens = Math.min(capacity, b.tokens + refill);
                b.lastRefillNanos = now;
            }
            if (b.tokens >= 1.0) {
                b.tokens -= 1.0;
                return true;
            }
            return false;
        }
    }
}
