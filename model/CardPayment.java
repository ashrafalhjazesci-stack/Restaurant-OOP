package com.restaurant.model;

import com.restaurant.exception.PaymentException;

import java.time.LocalDateTime;

public class CardPayment extends Payment {
    private final String cardNumber;

    public CardPayment(Order order, String cardNumber) {
        super(order);
        this.cardNumber = cardNumber;
    }

    @Override
    public PaymentMethod getMethod() { return PaymentMethod.CARD; }

    @Override
    public void process() throws PaymentException {
        if (cardNumber == null || !cardNumber.matches("\\d{16}"))
            throw new PaymentException("رقم البطاقة يجب أن يتكون من 16 رقماً.");
        setAmountPaid(getOrder().getTotal());
        setChange(0);
        setPaymentDate(LocalDateTime.now());
    }
}
