package com.restaurant.model;

import com.restaurant.exception.PaymentException;

import java.time.LocalDateTime;

/** صنف مجرد للدفع. كل طريقة دفع تعالج المبلغ بطريقتها. */
public abstract class Payment {
    private final Order order;
    private double amountPaid;
    private double change;
    private LocalDateTime paymentDate;

    protected Payment(Order order) { this.order = order; }

    public Order getOrder() { return order; }

    public double getAmountPaid() { return amountPaid; }
    protected void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public double getChange() { return change; }
    protected void setChange(double change) { this.change = change; }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    protected void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

    public abstract PaymentMethod getMethod();

    public abstract void process() throws PaymentException;
}
