package com.restaurant.dao;

import com.restaurant.exception.DatabaseException;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

/** يحفظ الطلب المدفوع وأصنافه وعملية الدفع في Transaction واحدة. */
public class OrderDao {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void savePaidOrder(Payment payment) throws DatabaseException {
        Connection c = DatabaseConnection.getInstance().getConnection();
        Order order = payment.getOrder();
        try {
            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO orders (employee_id, order_date, total, status) VALUES (?,?,?,'PAID')")) {
                ps.setInt(1, order.getEmployee().getId());
                ps.setString(2, order.getOrderDate().format(DATE_FORMAT));
                ps.setDouble(3, order.getTotal());
                ps.executeUpdate();
                order.setId(DatabaseConnection.lastInsertId(c));
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO order_items (order_id, item_id, quantity, unit_price) VALUES (?,?,?,?)")) {
                for (OrderItem line : order.getItems()) {
                    ps.setInt(1, order.getId());
                    ps.setInt(2, line.getMenuItem().getId());
                    ps.setInt(3, line.getQuantity());
                    ps.setDouble(4, line.getUnitPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO payments (order_id, method, amount_paid, change_amount, payment_date) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, order.getId());
                ps.setString(2, payment.getMethod().name());
                ps.setDouble(3, payment.getAmountPaid());
                ps.setDouble(4, payment.getChange());
                ps.setString(5, payment.getPaymentDate().format(DATE_FORMAT));
                ps.executeUpdate();
            }

            c.commit();
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) { }
            throw new DatabaseException("فشل حفظ الطلب، وتم التراجع عن جميع التغييرات.", e);
        } finally {
            try { c.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }
}
