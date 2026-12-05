package com.restaurant.model;

public enum Role {
    ADMIN("مدير"), EMPLOYEE("موظف");

    private final String label;

    Role(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
