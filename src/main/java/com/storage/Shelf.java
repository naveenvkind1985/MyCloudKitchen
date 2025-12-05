package com.storage;

import com.model.Order;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A storage shelf that can hold orders at specific temperatures.
 */
public class Shelf implements Storage {
    private final String name;
    private final int capacity;
    private final Map<String, Order> orders;
    private final String temperature;

    public Shelf(String name, int capacity, String temperature) {
        this.name = name;
        this.capacity = capacity;
        this.temperature = temperature;
        this.orders = new ConcurrentHashMap<>();
    }

    @Override
    public String getName() { return name; }

    @Override
    public boolean canStore(Order order) {
        return temperature.equals("room") || order.getTemp().equals(temperature);
    }

    @Override
    public boolean addOrder(Order order) {
        if (isFull() || !canStore(order)) return false;
        orders.put(order.getId(), order);
        return true;
    }

    @Override
    public Optional<Order> removeOrder(String orderId) {
        return Optional.ofNullable(orders.remove(orderId));
    }

    @Override
    public boolean isFull() {
        return orders.size() >= capacity;
    }

    @Override
    public boolean isEmpty() {
        return orders.isEmpty();
    }

    @Override
    public int getCapacity() { return capacity; }

    @Override
    public int getCurrentSize() { return orders.size(); }

    /**
     * Gets all orders on this shelf.
     */
    public Collection<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }
}