package com.restaurant.model;

/** سطر واحد في الطلب: صنف وكميته. */
public class OrderItem {
    private final MenuItem menuItem;
    private int quantity;
    private final double unitPrice;

    public OrderItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.unitPrice = menuItem.getPrice();
    }

    public MenuItem getMenuItem() { return menuItem; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getUnitPrice() { return unitPrice; }

    public double getSubtotal() { return unitPrice * quantity; }
}
