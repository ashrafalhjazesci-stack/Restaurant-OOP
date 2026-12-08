package com.restaurant.model;

public enum ItemCategory {
    MEAL("وجبة"), DRINK("مشروب");

    private final String label;

    ItemCategory(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
