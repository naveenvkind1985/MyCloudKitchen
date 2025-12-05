package com.model;

public enum Temperature {
    HOT("hot"),
    COLD("cold"),
    ROOM("room");

    private final String value;

    Temperature(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Temperature fromString(String value) {
        for (Temperature temp : values()) {
            if (temp.value.equals(value)) {
                return temp;
            }
        }
        throw new IllegalArgumentException("Unknown temperature: " + value);
    }
}