package com.restaurant.model;

import com.restaurant.exception.ValidationException;

/** وجبة طعام لها حجم (صغير / وسط / كبير). */
public class Meal extends MenuItem {
    private PortionSize portion;

    public Meal(int id, String name, double price, boolean available, PortionSize portion) {
        super(id, name, price, available);
        this.portion = portion;
    }

    public PortionSize getPortion() { return portion; }
    public void setPortion(PortionSize portion) { this.portion = portion; }

    @Override
    public ItemCategory getCategory() { return ItemCategory.MEAL; }

    @Override
    public String getDisplayName() { return getName() + " (" + portion + ")"; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (portion == null) throw new ValidationException("حجم الوجبة مطلوب.");
    }
}
