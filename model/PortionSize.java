package com.restaurant.model;

public enum PortionSize {
    SMALL("صغير"), MEDIUM("وسط"), LARGE("كبير");

    private final String label;

    PortionSize(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
