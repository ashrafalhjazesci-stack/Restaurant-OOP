package com.restaurant.model;

import com.restaurant.exception.ValidationException;

/** صنف مجرد لعنصر في قائمة الطعام. الأصناف الفعلية: Meal و Drink. */
public abstract class MenuItem implements Validatable {
    private int id;
    private String name;
    private double price;
    private boolean available;

    protected MenuItem(int id, String name, double price, boolean available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public abstract ItemCategory getCategory();

    /** الاسم الذي يظهر في القائمة وفي الإيصال. */
    public abstract String getDisplayName();

    @Override
    public void validate() throws ValidationException {
        if (name == null || name.isBlank())
            throw new ValidationException("اسم الصنف مطلوب.");
        if (price <= 0)
            throw new ValidationException("السعر يجب أن يكون أكبر من صفر.");
    }

    @Override
    public String toString() {
        return getDisplayName() + "  -  " + String.format("%.2f د.ل", price);
    }
}
