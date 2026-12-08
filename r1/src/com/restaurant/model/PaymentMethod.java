package com.restaurant.model;

public enum PaymentMethod {
    CASH("نقدي"), CARD("بطاقة");

    private final String label;

    PaymentMethod(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
