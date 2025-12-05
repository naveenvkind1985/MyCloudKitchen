package com.storage;

/**
 * Specialized storage for cold orders.
 */
public class Cooler extends Shelf {
    public Cooler() {
        super("cooler", 6, "cold");
    }
}