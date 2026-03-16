package com.hashtable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RealTimeAnalyticsDashboard {

    private final Map<String, Long> pageViews = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> uniqueVisitors = new ConcurrentHashMap<>();
    private final Map<String, Long> sourceCounts = new ConcurrentHashMap<>();

    public void processEvent(String url, String userId, String source) {
        pageViews.merge(url, 1L, Long::sum);
        uniqueVisitors.computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet()).add(userId);
        sourceCounts.merge(source.toLowerCase(), 1L, Long::sum);
    }

    public void printDashboard() {
        System.out.println("\n=== Real Time Analytics Dashboard ===");

        System.out.println("\nTop Pages:");
        pageViews.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> {
                    long unique = uniqueVisitors
                            .getOrDefault(e.getKey(), Collections.emptySet()).size();
                    System.out.printf("  %-40s %,6d views (%,6d unique)%n",
                            e.getKey(), e.getValue(), unique);
                });

        System.out.println("\nTraffic Sources:");
        long total = sourceCounts.values().stream().mapToLong(Long::longValue).sum();
        sourceCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  %-10s %.1f%%%n",
                        capitalize(e.getKey()) + ":",
                        total == 0 ? 0 : e.getValue() * 100.0 / total));
    }

    private String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static void main(String[] args) {
        RealTimeAnalyticsDashboard dashboard = new RealTimeAnalyticsDashboard();

        System.out.println("=== Problem 5: Real-Time Analytics Dashboard ===");

        String[] pages   = {
                "/article/breaking-news",
                "/sports/championship",
                "/tech/ai-update"
        };
        String[] sources = {"google", "facebook", "direct", "other"};
        Random rng = new Random(42);

        for (int i = 0; i < 200; i++) {
            dashboard.processEvent(
                    pages[rng.nextInt(pages.length)],
                    "user_" + rng.nextInt(50),
                    sources[rng.nextInt(sources.length)]
            );
        }

        dashboard.printDashboard();
    }
}