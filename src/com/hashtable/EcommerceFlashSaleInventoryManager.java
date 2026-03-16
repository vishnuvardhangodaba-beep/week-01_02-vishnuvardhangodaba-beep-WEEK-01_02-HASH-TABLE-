package com.hashtable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class EcommerceFlashSaleInventoryManager {

    private final ConcurrentHashMap<String, AtomicInteger> inventory = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Queue<Integer>> waitingLists = new ConcurrentHashMap<>();

    public void addProduct(String productId, int stock) {
        inventory.put(productId, new AtomicInteger(stock));
        waitingLists.put(productId, new LinkedList<>());
    }

    public int checkStock(String productId) {
        AtomicInteger stock = inventory.get(productId);
        return (stock == null) ? -1 : Math.max(stock.get(), 0);
    }

    public String purchaseItem(String productId, int userId) {
        AtomicInteger stock = inventory.get(productId);
        if (stock == null) return "Product not found";

        int remaining = stock.decrementAndGet();
        if (remaining >= 0)
            return "Success, " + remaining + " units remaining";

        stock.incrementAndGet();
        Queue<Integer> waitList = waitingLists.get(productId);
        synchronized (waitList) {
            waitList.offer(userId);
            int position = new ArrayList<>(waitList).indexOf(userId) + 1;
            return "Added to waiting list, position #" + position;
        }
    }

    public List<Integer> getWaitingList(String productId) {
        Queue<Integer> q = waitingLists.get(productId);
        return (q == null) ? Collections.emptyList() : new ArrayList<>(q);
    }

    public static void main(String[] args) {
        EcommerceFlashSaleInventoryManager manager = new EcommerceFlashSaleInventoryManager();
        manager.addProduct("IPHONE15_256GB", 3);

        System.out.println("=== Problem 2: E-commerce Flash Sale Inventory Manager ===");
        System.out.println("checkStock(IPHONE15_256GB) → " +
                manager.checkStock("IPHONE15_256GB") + " units available");
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 11111));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 99999));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 88888));
        System.out.println("Waiting list: " + manager.getWaitingList("IPHONE15_256GB"));
    }
}