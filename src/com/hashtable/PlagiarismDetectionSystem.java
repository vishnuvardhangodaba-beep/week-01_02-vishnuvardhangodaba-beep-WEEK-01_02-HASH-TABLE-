package com.hashtable;

import java.util.*;

public class PlagiarismDetectionSystem {

    private static final int N = 5;
    private final Map<String, Set<String>> index = new HashMap<>();
    private final Map<String, List<String>> docNgrams = new HashMap<>();

    public void indexDocument(String docId, String content) {
        List<String> ngrams = extractNgrams(content);
        docNgrams.put(docId, ngrams);
        for (String ng : ngrams)
            index.computeIfAbsent(ng, k -> new HashSet<>()).add(docId);
        System.out.println("Indexed \"" + docId + "\" → " + ngrams.size() + " n-grams extracted");
    }

    public void analyzeDocument(String docId, String content) {
        System.out.println("\nanalyzeDocument(\"" + docId + "\")");
        List<String> ngrams = extractNgrams(content);
        System.out.println("→ Extracted " + ngrams.size() + " n-grams");

        Map<String, Integer> matchCounts = new HashMap<>();
        for (String ng : ngrams)
            for (String other : index.getOrDefault(ng, Collections.emptySet()))
                if (!other.equals(docId))
                    matchCounts.merge(other, 1, Integer::sum);

        if (matchCounts.isEmpty()) {
            System.out.println("→ No similarities found.");
            return;
        }

        matchCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(e -> {
                    double similarity = ngrams.isEmpty() ? 0
                            : e.getValue() * 100.0 / ngrams.size();
                    String flag = similarity >= 50 ? " ← PLAGIARISM DETECTED"
                            : similarity >= 15 ? " ← suspicious"
                            : "";
                    System.out.printf("→ Found %d matching n-grams with \"%s\"%n",
                            e.getValue(), e.getKey());
                    System.out.printf("→ Similarity: %.1f%%%s%n", similarity, flag);
                });
    }

    private List<String> extractNgrams(String text) {
        String[] words = text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .trim()
                .split("\\s+");
        List<String> ngrams = new ArrayList<>();
        for (int i = 0; i <= words.length - N; i++) {
            StringJoiner sj = new StringJoiner(" ");
            for (int j = i; j < i + N; j++) sj.add(words[j]);
            ngrams.add(sj.toString());
        }
        return ngrams;
    }

    public static void main(String[] args) {
        PlagiarismDetectionSystem detector = new PlagiarismDetectionSystem();

        System.out.println("=== Problem 4: Plagiarism Detection System ===");

        String original = "The quick brown fox jumps over the lazy dog near the river bank "
                + "and the fox was very happy to find food in the forest near the river";

        String essay089 = "A quick brown fox was seen jumping over a lazy dog near the river "
                + "bank in the early morning hours when the sun was rising over the hills";

        String essay092 = "The quick brown fox jumps over the lazy dog near the river bank "
                + "and the fox was very happy to find food in the forest near the river "
                + "and it kept running through the woods all day long";

        detector.indexDocument("essay_089.txt", essay089);
        detector.indexDocument("essay_092.txt", essay092);
        detector.analyzeDocument("essay_123.txt", original);
    }
}