package com.restaurant.model;

import com.restaurant.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order implements Validatable {
    private int id;
    private final User employee;
    private LocalDateTime orderDate;
    private final List<OrderItem> items = new ArrayList<>();

    public Order(User employee) {
        this.employee = employee;
        this.orderDate = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public User getEmployee() { return employee; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    /** عرض للقراءة فقط: التعديل يتم عبر addItem و removeItem. */
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }

    /** يضيف صنفاً للطلب، وإذا كان موجوداً تزيد كميته. */
    public void addItem(MenuItem item, int quantity) throws ValidationException {
        if (item == null) throw new ValidationException("الرجاء اختيار صنف من القائمة.");
        if (!item.isAvailable()) throw new ValidationException(item.getName() + " غير متوفر حالياً.");
        if (quantity <= 0) throw new ValidationException("الكمية يجب أن تكون أكبر من صفر.");
        for (OrderItem line : items) {
            if (line.getMenuItem().getId() == item.getId()) {
                line.setQuantity(line.getQuantity() + quantity);
                return;
            }
        }
        items.add(new OrderItem(item, quantity));
    }

    public void removeItem(int index) throws ValidationException {
        if (index < 0 || index >= items.size())
            throw new ValidationException("الرجاء اختيار صنف من الطلب لحذفه.");
        items.remove(index);
    }

    public double getTotal() {
        double total = 0;
        for (OrderItem line : items) total += line.getSubtotal();
        return total;
    }

    public boolean isEmpty() { return items.isEmpty(); }

    @Override
    public void validate() throws ValidationException {
        if (employee == null) throw new ValidationException("الطلب يجب أن يرتبط بموظف.");
        if (items.isEmpty()) throw new ValidationException("الطلب فارغ. أضف صنفاً واحداً على الأقل.");
    }
}
