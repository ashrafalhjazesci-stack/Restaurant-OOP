package com.restaurant.model;

import com.restaurant.exception.PaymentException;

import java.time.LocalDateTime;

public class CashPayment extends Payment {
    private final double cashGiven;

    public CashPayment(Order order, double cashGiven) {
        super(order);
        this.cashGiven = cashGiven;
    }

    @Override
    public PaymentMethod getMethod() { return PaymentMethod.CASH; }

    @Override
    public void process() throws PaymentException {
        double total = getOrder().getTotal();
        if (cashGiven < total)
            throw new PaymentException(String.format(
                    "المبلغ غير كافٍ. الإجمالي %.2f د.ل والمستلم %.2f د.ل.", total, cashGiven));
        setAmountPaid(cashGiven);
        setChange(cashGiven - total);
        setPaymentDate(LocalDateTime.now());
    }
}
