package com.hashtable;

import java.util.*;

public class MultiLevelCacheSystem {

    private final LinkedHashMap<String, String> l1 =
            new LinkedHashMap<>(10, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, String> e) {
                    return size() > 10;
                }
            };

    private final LinkedHashMap<String, String> l2 =
            new LinkedHashMap<>(50, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, String> e) {
                    return size() > 50;
                }
            };

    private final Map<String, String>  l3          = new HashMap<>();
    private final Map<String, Integer> accessCount = new HashMap<>();

    private long l1Hits = 0, l2Hits = 0, l3Hits = 0, misses = 0;

    public void seedDatabase(String id, String data) {
        l3.put(id, data);
    }

    public String getVideo(String id) {
        System.out.println("\ngetVideo(\"" + id + "\")");

        String data = l1.get(id);
        if (data != null) {
            l1Hits++;
            System.out.println("→ L1 Cache HIT (0.5ms)");
            return data;
        }
        System.out.println("→ L1 Cache MISS");

        data = l2.get(id);
        if (data != null) {
            l2Hits++;
            System.out.println("→ L2 Cache HIT (5ms)");
            int count = accessCount.merge(id, 1, Integer::sum);
            if (count >= 3) {
                l1.put(id, data);
                System.out.println("→ Promoted to L1 (access count: " + count + ")");
            }
            System.out.println("→ Total: 5.5ms");
            return data;
        }
        System.out.println("→ L2 Cache MISS");

        data = l3.get(id);
        if (data != null) {
            l3Hits++;
            System.out.println("→ L3 Database HIT (150ms)");
            l2.put(id, data);
            accessCount.put(id, 1);
            System.out.println("→ Added to L2 (access count: 1)");
            System.out.println("→ Total: 150ms");
            return data;
        }

        misses++;
        System.out.println("→ NOT FOUND in any level");
        return null;
    }

    public void invalidate(String id) {
        l1.remove(id);
        l2.remove(id);
        accessCount.remove(id);
        System.out.println("invalidate(\"" + id + "\") → evicted from L1 and L2");
    }

    public void getStatistics() {
        long total = l1Hits + l2Hits + l3Hits + misses;
        System.out.println("\ngetStatistics() →");
        System.out.printf("  L1: Hit Rate %.0f%%, Avg Time: 0.5ms%n",
                total == 0 ? 0 : l1Hits * 100.0 / total);
        System.out.printf("  L2: Hit Rate %.0f%%, Avg Time: 5ms%n",
                total == 0 ? 0 : l2Hits * 100.0 / total);
        System.out.printf("  L3: Hit Rate %.0f%%, Avg Time: 150ms%n",
                total == 0 ? 0 : l3Hits * 100.0 / total);
        System.out.printf("  Overall: Hit Rate %.0f%%%n",
                total == 0 ? 0 : (total - misses) * 100.0 / total);
    }

    public static void main(String[] args) {
        MultiLevelCacheSystem cache = new MultiLevelCacheSystem();

        System.out.println("=== Problem 10: Multi-Level Cache System ===");
        for (int i = 1; i <= 5; i++)
            cache.seedDatabase("video_" + i, "VideoData_" + i);

        cache.getVideo("video_1");
        cache.getVideo("video_1");
        cache.getVideo("video_1");
        cache.getVideo("video_1");
        cache.getVideo("video_999");
        cache.getStatistics();
    }
}