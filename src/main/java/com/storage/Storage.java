package com.storage;

import com.model.Order;
import java.util.Optional;

/**
 * Interface for storage units in the kitchen.
 */
public interface Storage {
    String getName();
    boolean canStore(Order order);
    boolean addOrder(Order order);
    Optional<Order> removeOrder(String orderId);
    boolean isFull();
    boolean isEmpty();
    int getCapacity();
    int getCurrentSize();
}


