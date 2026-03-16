package com.hashtable;

import java.util.*;

public class TwoSumFinancialTransactions {

    static class Transaction {
        int    id;
        double amount;
        String merchant, account;
        long   timestamp;

        Transaction(int id, double amount, String merchant,
                    String account, long timestamp) {
            this.id        = id;
            this.amount    = amount;
            this.merchant  = merchant;
            this.account   = account;
            this.timestamp = timestamp;
        }

        public String toString() {
            return "{id:" + id + ", amount:" + amount
                    + ", merchant:\"" + merchant + "\"}";
        }
    }

    private final List<Transaction> txns;

    public TwoSumFinancialTransactions(List<Transaction> txns) {
        this.txns = txns;
    }

    public List<int[]> findTwoSum(double target) {
        List<int[]> result = new ArrayList<>();
        Map<Double, Integer> seen = new HashMap<>();
        for (int i = 0; i < txns.size(); i++) {
            double comp = target - txns.get(i).amount;
            if (seen.containsKey(comp))
                result.add(new int[]{seen.get(comp), i});
            seen.put(txns.get(i).amount, i);
        }
        return result;
    }

    public List<int[]> findTwoSumInWindow(double target, long windowMinutes) {
        List<int[]> result = new ArrayList<>();
        for (int i = 0; i < txns.size(); i++)
            for (int j = i + 1; j < txns.size(); j++) {
                Transaction a = txns.get(i), b = txns.get(j);
                if (Math.abs(a.amount + b.amount - target) < 1e-9
                        && Math.abs(a.timestamp - b.timestamp) <= windowMinutes)
                    result.add(new int[]{i, j});
            }
        return result;
    }

    public List<List<Integer>> findKSum(int k, double target) {
        List<List<Integer>> result = new ArrayList<>();
        kHelper(0, k, target, new ArrayList<>(), result);
        return result;
    }

    private void kHelper(int start, int k, double rem,
                         List<Integer> cur, List<List<Integer>> res) {
        if (k == 0) {
            if (Math.abs(rem) < 1e-9) res.add(new ArrayList<>(cur));
            return;
        }
        for (int i = start; i < txns.size(); i++) {
            cur.add(i);
            kHelper(i + 1, k - 1, rem - txns.get(i).amount, cur, res);
            cur.remove(cur.size() - 1);
        }
    }

    public Map<String, List<Transaction>> detectDuplicates() {
        Map<String, List<Transaction>> groups = new HashMap<>();
        for (Transaction t : txns)
            groups.computeIfAbsent(t.amount + "|" + t.merchant,
                    k -> new ArrayList<>()).add(t);
        Map<String, List<Transaction>> dups = new LinkedHashMap<>();
        groups.forEach((k, v) -> {
            Set<String> accounts = new HashSet<>();
            v.forEach(t -> accounts.add(t.account));
            if (accounts.size() > 1) dups.put(k, v);
        });
        return dups;
    }

    public static void main(String[] args) {
        List<Transaction> list = Arrays.asList(
                new Transaction(1, 500, "Store A", "acc1", 600),
                new Transaction(2, 300, "Store B", "acc2", 615),
                new Transaction(3, 200, "Store C", "acc3", 630),
                new Transaction(4, 500, "Store A", "acc2", 640)
        );

        TwoSumFinancialTransactions analyzer =
                new TwoSumFinancialTransactions(list);

        System.out.println("=== Problem 9: Two-Sum for Financial Transactions ===");

        System.out.print("findTwoSum(target=500) → ");
        analyzer.findTwoSum(500).forEach(p ->
                System.out.print("(id:" + list.get(p[0]).id
                        + ", id:" + list.get(p[1]).id + ") "));
        System.out.println();

        System.out.print("findTwoSumInWindow(500, 60min) → ");
        analyzer.findTwoSumInWindow(500, 60).forEach(p ->
                System.out.print("(id:" + list.get(p[0]).id
                        + ", id:" + list.get(p[1]).id + ") "));
        System.out.println();

        System.out.print("findKSum(k=3, target=1000) → ");
        analyzer.findKSum(3, 1000).forEach(combo -> {
            System.out.print("[");
            combo.forEach(i -> System.out.print("id:" + list.get(i).id + " "));
            System.out.print("] ");
        });
        System.out.println();

        System.out.println("detectDuplicates() → " + analyzer.detectDuplicates());
    }
}