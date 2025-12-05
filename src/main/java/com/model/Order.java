package com.model;

import java.time.Instant;

/**
 * Represents a food order in the kitchen management system.
 * Each order has a unique identifier, name, temperature requirement,
 * price, and shelf life. Tracks order status throughout its lifecycle.
 *
 * @author Kitchen Team
 * @version 1.0
 */
public class Order {
    private final String id;
    private final String name;
    private final String temp;
    private final double price;
    private final long shelfLife;
    private final Instant creationTime;
    private boolean pickedUp;
    private boolean discarded;

    /**
     * Constructs a new Order with the specified parameters.
     *
     * @param id the unique identifier for the order
     * @param name the name of the food item
     * @param temp the temperature requirement ("hot", "cold", or "room")
     * @param price the price of the order in dollars
     * @param shelfLife the maximum shelf life in seconds
     */
    public Order(String id, String name, String temp, double price, long shelfLife) {
        this.id = id;
        this.name = name;
        this.temp = temp;
        this.price = price;
        this.shelfLife = shelfLife;
        this.creationTime = Instant.now();
        this.pickedUp = false;
        this.discarded = false;
    }

    /**
     * Returns the unique identifier of this order.
     *
     * @return the order ID
     */
    public String getId() { return id; }

    /**
     * Returns the name of the food item.
     *
     * @return the order name
     */
    public String getName() { return name; }

    /**
     * Returns the temperature requirement of this order.
     *
     * @return the temperature ("hot", "cold", or "room")
     */
    public String getTemp() { return temp; }

    /**
     * Returns the price of this order.
     *
     * @return the price in dollars
     */
    public double getPrice() { return price; }

    /**
     * Returns the maximum shelf life of this order.
     *
     * @return shelf life in seconds
     */
    public long getShelfLife() { return shelfLife; }

    /**
     * Returns the creation time of this order.
     *
     * @return the instant when the order was created
     */
    public Instant getCreationTime() { return creationTime; }

    /**
     * Checks if this order has been picked up by a customer.
     *
     * @return true if the order has been picked up, false otherwise
     */
    public boolean isPickedUp() { return pickedUp; }

    /**
     * Checks if this order has been discarded due to expiration.
     *
     * @return true if the order has been discarded, false otherwise
     */
    public boolean isDiscarded() { return discarded; }

    /**
     * Checks if the order has expired based on its shelf life.
     * An order is expired if the elapsed time since creation exceeds its shelf life.
     *
     * @return true if the order has expired, false otherwise
     */
    public boolean isExpired() {
        long elapsedSeconds = Instant.now().getEpochSecond() - creationTime.getEpochSecond();
        return elapsedSeconds >= shelfLife;
    }

    /**
     * Calculates the remaining shelf life of this order.
     *
     * @return the remaining shelf life in seconds, or 0 if expired
     */
    public long getRemainingShelfLife() {
        long elapsedSeconds = Instant.now().getEpochSecond() - creationTime.getEpochSecond();
        return Math.max(0, shelfLife - elapsedSeconds);
    }

    /**
     * Marks this order as picked up by a customer.
     *
     * @throws IllegalStateException if the order has already been discarded
     */
    public void markAsPickedUp() {
        if (discarded) {
            throw new IllegalStateException("Cannot pick up discarded order: " + id);
        }
        this.pickedUp = true;
    }

    /**
     * Marks this order as discarded due to expiration.
     */
    public void markAsDiscarded() {
        this.discarded = true;
    }

    /**
     * Returns a string representation of this order.
     *
     * @return a string containing order details and status
     */
    @Override
    public String toString() {
        return String.format("Order{id=%s, name=%s, temp=%s, price=$%.2f, remaining=%ds, status=%s}",
                id, name, temp, price, getRemainingShelfLife(),
                pickedUp ? "PICKED_UP" : discarded ? "DISCARDED" : "ACTIVE");
    }
}