package com.hashtable;

import java.time.*;

public class ParkingLotManagement {

    private enum Status { EMPTY, OCCUPIED, DELETED }

    private final Slot[] slots;
    private final int    capacity;
    private int  occupied    = 0;
    private long totalProbes = 0, vehicleCount = 0;

    public ParkingLotManagement(int capacity) {
        this.capacity = capacity;
        this.slots    = new Slot[capacity];
        for (int i = 0; i < capacity; i++) slots[i] = new Slot();
    }

    public int parkVehicle(String plate) {
        if (occupied >= capacity) {
            System.out.println("Lot is FULL");
            return -1;
        }
        int idx    = Math.abs(plate.hashCode()) % capacity;
        int probes = 0;
        while (slots[idx].status == Status.OCCUPIED) {
            probes++;
            idx = (idx + 1) % capacity;
        }
        slots[idx]    = new Slot(plate);
        occupied++;
        totalProbes  += probes;
        vehicleCount++;
        System.out.printf("parkVehicle(\"%s\") → Assigned spot #%d (%d probes)%n",
                plate, idx, probes);
        return idx;
    }

    public void exitVehicle(String plate) {
        for (int i = 0; i < capacity; i++) {
            if (slots[i].status == Status.OCCUPIED
                    && plate.equals(slots[i].plate)) {
                long mins = Duration.between(slots[i].entry,
                        LocalDateTime.now()).toMinutes();
                double fee = Math.max(mins / 60.0, 0.25) * 5.0;
                slots[i]  = new Slot();
                slots[i].status = Status.DELETED;
                occupied--;
                System.out.printf(
                        "exitVehicle(\"%s\") → Spot #%d freed, Duration: %dm, Fee: $%.2f%n",
                        plate, i, mins, fee);
                return;
            }
        }
        System.out.println("Vehicle not found: " + plate);
    }

    public void getStatistics() {
        System.out.printf(
                "getStatistics() → Occupancy: %.0f%%, Avg Probes: %.1f%n",
                occupied * 100.0 / capacity,
                vehicleCount == 0 ? 0 : (double) totalProbes / vehicleCount);
    }

    static class Slot {
        Status        status = Status.EMPTY;
        String        plate;
        LocalDateTime entry;

        Slot() {}
        Slot(String plate) {
            this.status = Status.OCCUPIED;
            this.plate  = plate;
            this.entry  = LocalDateTime.now();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ParkingLotManagement lot = new ParkingLotManagement(10);

        System.out.println("=== Problem 8: Parking Lot Management with Open Addressing ===");