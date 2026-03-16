package com.hashtable;

import java.util.*;

public class SocialMediaUsernameAvailabilityChecker {

    private final Map<String, Integer> registeredUsers = new HashMap<>();
    private final Map<String, Integer> attemptFrequency = new HashMap<>();

    public void registerUser(String username, int userId) {
        registeredUsers.put(username.toLowerCase(), userId);
    }

    public boolean checkAvailability(String username) {
        String lower = username.toLowerCase();
        attemptFrequency.merge(lower, 1, Integer::sum);
        return !registeredUsers.containsKey(lower);
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        String lower = username.toLowerCase();
        for (int i = 1; i <= 5; i++) {
            String candidate = lower + i;
            if (!registeredUsers.containsKey(candidate))
                suggestions.add(candidate);
        }
        String dotVersion = lower.replace("_", ".");
        if (!registeredUsers.containsKey(dotVersion))
            suggestions.add(dotVersion);
        String prefixed = "_" + lower;
        if (!registeredUsers.containsKey(prefixed))
            suggestions.add(prefixed);
        return suggestions;
    }

    public String getMostAttempted() {
        return attemptFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public int getAttemptCount(String username) {
        return attemptFrequency.getOrDefault(username.toLowerCase(), 0);
    }

    public static void main(String[] args) {
        SocialMediaUsernameAvailabilityChecker checker =
                new SocialMediaUsernameAvailabilityChecker();

        checker.registerUser("john_doe", 1001);
        checker.registerUser("admin", 1002);
        checker.registerUser("jane", 1003);

        System.out.println("=== Problem 1: Social Media Username Availability Checker ===");
        System.out.println("checkAvailability(john_doe) → " + checker.checkAvailability("john_doe"));
        System.out.println("checkAvailability(jane_smith) → " + checker.checkAvailability("jane_smith"));

        for (int i = 0; i < 10; i++) checker.checkAvailability("admin");

        System.out.println("suggestAlternatives(john_doe) → " + checker.suggestAlternatives("john_doe"));
        System.out.println("getMostAttempted() → " + checker.getMostAttempted()
                + " (" + checker.getAttemptCount("admin") + " attempts)");
    }
}