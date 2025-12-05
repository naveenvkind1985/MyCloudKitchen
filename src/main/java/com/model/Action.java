package com.model;

import java.time.Instant;

/**
 * Represents an action performed in the kitchen system.
 */
public class Action {
    private final Instant timestamp;
    private final String orderId;
    private final String action;
    private final String target;

    public Action(Instant timestamp, String orderId, String action, String target) {
        this.timestamp = timestamp;
        this.orderId = orderId;
        this.action = action;
        this.target = target;
    }

    // Getters
    public Instant getTimestamp() { return timestamp; }
    public String getOrderId() { return orderId; }
    public String getAction() { return action; }
    public String getTarget() { return target; }

    @Override
    public String toString() {
        return String.format("[%s] %s: order=%s, target=%s",
                timestamp, action, orderId, target);
    }
}