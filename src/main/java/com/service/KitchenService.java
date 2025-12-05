package com.service;

import com.model.Order;
import com.model.Action;
import com.storage.Shelf;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class KitchenService {
    private final Map<String, Shelf> shelves;
    private final Map<String, Order> activeOrders;
    private final List<Action> actionLedger;

    // Track orders for reporting
    private final Map<String, Order> allOrders;

    public KitchenService() {
        this.shelves = new ConcurrentHashMap<>();
        this.activeOrders = new ConcurrentHashMap<>();
        this.actionLedger = new CopyOnWriteArrayList<>();
        this.allOrders = new ConcurrentHashMap<>();
        initializeShelves();
    }

    private void initializeShelves() {
        shelves.put("hot", new Shelf("hot", 10, "hot"));
        shelves.put("cold", new Shelf("cold", 10, "cold"));
        shelves.put("frozen", new Shelf("frozen", 10, "frozen"));
        shelves.put("overflow", new Shelf("overflow", 15, "room"));
    }

    public void placeOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        // Store order for reporting
        allOrders.put(order.getId(), order);

        String orderName = order.getName();
        String temperature = order.getTemp();

        Shelf shelf = getShelfForTemperature(temperature);

        if (shelf.addOrder(order)) {
            activeOrders.put(order.getId(), order);
            // FIXED: Simple, consistent format for Excel parsing
            logAction("PLACED", order.getId(),
                    String.format("%s|%s|%.2f|%d|%s",
                            orderName, temperature, order.getPrice(), order.getShelfLife(), shelf.getName()));
            System.out.printf("Placed: %s on %s shelf%n", orderName, temperature);
        } else {
            Shelf overflow = shelves.get("overflow");
            if (overflow != null && overflow.addOrder(order)) {
                activeOrders.put(order.getId(), order);
                logAction("PLACED_OVERFLOW", order.getId(),
                        String.format("%s|%s|%.2f|%d|overflow",
                                orderName, temperature, order.getPrice(), order.getShelfLife()));
                System.out.printf("Placed on overflow: %s (%s shelf full)%n", orderName, temperature);
            } else {
                logAction("REJECTED", order.getId(),
                        String.format("%s|%s|%.2f", orderName, temperature, order.getPrice()));
                System.out.printf("Rejected: %s - no shelf capacity%n", orderName);
            }
        }
    }

    public boolean pickupOrder(String orderId) {
        Order order = activeOrders.get(orderId);
        if (order == null) {
            System.out.printf("Order %s not found%n", orderId);
            return false;
        }

        if (order.isExpired()) {
            if (!order.isDiscarded()) {
                order.markAsDiscarded();
                removeOrderFromShelf(orderId);
                activeOrders.remove(orderId);
                logAction("EXPIRED", orderId,
                        String.format("%s|%.2f", order.getName(), order.getPrice()));
                System.out.printf("Expired: %s (Order %s)%n", order.getName(), order.getId());
            }
            return false;
        }

        if (order.isPickedUp()) {
            System.out.printf("Order %s already picked up%n", order.getId());
            return false;
        }

        order.markAsPickedUp();
        removeOrderFromShelf(orderId);
        activeOrders.remove(orderId);
        logAction("PICKED_UP", orderId,
                String.format("%s|%.2f", order.getName(), order.getPrice()));
        System.out.printf("Picked up: %s (Order %s)%n", order.getName(), order.getId());
        return true;
    }

    public List<Action> getActionLedger() {
        return Collections.unmodifiableList(new ArrayList<>(actionLedger));
    }

    /**
     * NEW: Get all orders for Excel reporting
     */
    public Map<String, Order> getAllOrders() {
        return new HashMap<>(allOrders);
    }

    /**
     * NEW: Get shelf utilization for Excel reporting
     */
    public Map<String, Integer> getShelfUtilization() {
        Map<String, Integer> utilization = new HashMap<>();
        for (Map.Entry<String, Shelf> entry : shelves.entrySet()) {
            utilization.put(entry.getKey(), entry.getValue().getCurrentSize());
        }
        return utilization;
    }

    private Shelf getShelfForTemperature(String temp) {
        Shelf primaryShelf = shelves.get(temp);
        return primaryShelf != null ? primaryShelf : shelves.get("overflow");
    }

    private void removeOrderFromShelf(String orderId) {
        for (Shelf shelf : shelves.values()) {
            if (shelf.removeOrder(orderId).isPresent()) {
                break;
            }
        }
    }

    private void logAction(String actionType, String orderId, String details) {
        actionLedger.add(new Action(Instant.now(), orderId, actionType, details));
    }
}