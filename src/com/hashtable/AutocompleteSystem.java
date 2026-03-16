package com.hashtable;

import java.util.*;
import java.util.stream.Collectors;

public class AutocompleteSystem {

    private final Map<String, Long> frequency = new HashMap<>();
    private final TrieNode root = new TrieNode();

    public void addQuery(String query, long freq) {
        String lower = query.toLowerCase().trim();
        frequency.merge(lower, freq, Long::sum);
        insert(lower);
    }

    public void updateFrequency(String query) {
        String lower = query.toLowerCase().trim();
        boolean isNew = !frequency.containsKey(lower);
        frequency.merge(lower, 1L, Long::sum);
        if (isNew) insert(lower);
        System.out.println("updateFrequency(\"" + lower + "\") → " + frequency.get(lower));
    }

    public List<String> search(String prefix) {
        Set<String> candidates = getCandidates(prefix.toLowerCase().trim());
        return candidates.stream()
                .sorted(Comparator.comparingLong(
                        (String q) -> frequency.getOrDefault(q, 0L)).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }

    private void insert(String word) {
        TrieNode cur = root;
        for (char c : word.toCharArray()) {
            cur.children.putIfAbsent(c, new TrieNode());
            cur = cur.children.get(c);
        }
        cur.isEnd = true;
    }

    private Set<String> getCandidates(String prefix) {
        TrieNode cur = root;
        for (char c : prefix.toCharArray()) {
            cur = cur.children.get(c);
            if (cur == null) return Collections.emptySet();
        }
        Set<String> results = new HashSet<>();
        collectAll(cur, new StringBuilder(prefix), results);
        return results;
    }

    private void collectAll(TrieNode node, StringBuilder sb, Set<String> results) {
        if (node.isEnd) results.add(sb.toString());
        for (Map.Entry<Character, TrieNode> e : node.children.entrySet()) {
            sb.append(e.getKey());
            collectAll(e.getValue(), sb, results);
            sb.deleteCharAt(sb.length() - 1);
        }
    }

    static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isEnd = false;
    }

    public static void main(String[] args) {
        AutocompleteSystem ac = new AutocompleteSystem();

        System.out.println("=== Problem 7: Autocomplete System for Search Engine ===");
        ac.addQuery("java tutorial",    1_234_567);
        ac.addQuery("javascript",         987_654);
        ac.addQuery("java download",      456_789);
        ac.addQuery("java 21 features",         1);
        ac.addQuery("jakarta ee",         123_000);
        ac.addQuery("javascript es6",     300_000);

        System.out.println("\nsearch(\"jav\") →");
        List<String> results = ac.search("jav");
        for (int i = 0; i < results.size(); i++)
            System.out.printf("  %d. \"%s\" (%,d searches)%n",
                    i + 1, results.get(i), ac.frequency.get(results.get(i)));

        System.out.println();
        ac.updateFrequency("java 21 features");
        ac.updateFrequency("java 21 features");
    }
}