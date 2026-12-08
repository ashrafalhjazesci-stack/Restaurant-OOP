package com.restaurant.model;

/** مشروب. */
public class Drink extends MenuItem {

    public Drink(int id, String name, double price, boolean available) {
        super(id, name, price, available);
    }

    @Override
    public ItemCategory getCategory() { return ItemCategory.DRINK; }

    @Override
    public String getDisplayName() { return getName(); }
}
