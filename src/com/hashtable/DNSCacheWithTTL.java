package com.hashtable;

import java.util.*;

public class DNSCacheWithTTL {

    private static final int CAPACITY = 100;
    private long hits = 0, misses = 0;

    private final LinkedHashMap<String, DNSEntry> cache =
            new LinkedHashMap<>(CAPACITY, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> e) {
                    return size() > CAPACITY;
                }
            };

    public String resolve(String domain) {
        synchronized (cache) {
            DNSEntry entry = cache.get(domain);

            if (entry != null && !entry.isExpired()) {
                hits++;
                System.out.println("resolve(\"" + domain + "\") → Cache HIT → "
                        + entry.ipAddress);
                return entry.ipAddress;
            }

            misses++;
            String ip = fakeUpstream(domain);
            cache.put(domain, new DNSEntry(ip, 300));
            System.out.println("resolve(\"" + domain + "\") → Cache MISS → "
                    + ip + " (TTL: 300s)");
            return ip;
        }
    }

    public void removeExpiredEntries() {
        synchronized (cache) {
            cache.entrySet().removeIf(e -> e.getValue().isExpired());
        }
    }

    public void getCacheStats() {
        long total = hits + misses;
        double hitRate = total == 0 ? 0 : hits * 100.0 / total;
        System.out.printf("getCacheStats() → Hit Rate: %.1f%%, Total Lookups: %d%n",
                hitRate, total);
    }

    private String fakeUpstream(String domain) {
        int h = Math.abs(domain.hashCode());
        return (h % 256) + "." + ((h >> 8) % 256) + "."
                + ((h >> 16) % 256) + "." + ((h >> 24) % 256);
    }

    static class DNSEntry {
        String ipAddress;
        long expiryTime;

        DNSEntry(String ip, int ttlSeconds) {
            this.ipAddress  = ip;
            this.expiryTime = System.currentTimeMillis() + ttlSeconds * 1000L;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    public static void main(String[] args) {
        DNSCacheWithTTL dns = new DNSCacheWithTTL();

        System.out.println("=== Problem 3: DNS Cache with TTL ===");
        dns.resolve("google.com");
        dns.resolve("google.com");
        dns.resolve("github.com");
        dns.resolve("github.com");
        dns.resolve("openai.com");
        dns.resolve("google.com");
        dns.getCacheStats();
    }
}