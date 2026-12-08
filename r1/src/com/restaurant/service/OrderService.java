package com.restaurant.service;

import com.restaurant.dao.OrderDao;
import com.restaurant.exception.DatabaseException;
import com.restaurant.exception.PaymentException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Payment;
import com.restaurant.model.Receipt;

public class OrderService {
    private final OrderDao orderDao = new OrderDao();

    /** يتحقق من الطلب، ينفذ الدفع، يحفظ كل شيء، ثم يرجع الإيصال. */
    public Receipt checkout(Payment payment)
            throws ValidationException, PaymentException, DatabaseException {
        payment.getOrder().validate();
        payment.process();   // Polymorphism: نقدي أو بطاقة
        orderDao.savePaidOrder(payment);
        return new Receipt(payment);
    }
}
