package com.restaurant.dao;

import com.restaurant.exception.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** استعلامات للقراءة فقط تستخدمها شاشة التقارير. */
public class ReportDao {

    private Connection conn() throws DatabaseException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /** يرجع {عدد الطلبات، إجمالي المبيعات} بين تاريخين. */
    public double[] getSummary(LocalDate from, LocalDate to) throws DatabaseException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(total),0) FROM orders "
                   + "WHERE status='PAID' AND DATE(order_date) BETWEEN ? AND ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, from.toString());
            ps.setString(2, to.toString());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new double[]{rs.getInt(1), rs.getDouble(2)};
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل ملخص المبيعات.", e);
        }
    }

    public List<Object[]> getOrders(LocalDate from, LocalDate to) throws DatabaseException {
        return rows("SELECT o.order_id, o.order_date, u.full_name, "
                  + "CASE p.method WHEN 'CASH' THEN 'نقدي' ELSE 'بطاقة' END, ROUND(o.total,2) "
                  + "FROM orders o JOIN users u ON o.employee_id = u.user_id "
                  + "LEFT JOIN payments p ON p.order_id = o.order_id "
                  + "WHERE o.status='PAID' AND DATE(o.order_date) BETWEEN ? AND ? "
                  + "ORDER BY o.order_date DESC", from, to, 5);
    }

    public List<Object[]> getTopItems(LocalDate from, LocalDate to) throws DatabaseException {
        return rows("SELECT m.name, CASE m.category WHEN 'MEAL' THEN 'وجبة' ELSE 'مشروب' END, "
                  + "SUM(oi.quantity) qty, ROUND(SUM(oi.quantity*oi.unit_price),2) "
                  + "FROM order_items oi JOIN menu_items m ON oi.item_id = m.item_id "
                  + "JOIN orders o ON oi.order_id = o.order_id "
                  + "WHERE o.status='PAID' AND DATE(o.order_date) BETWEEN ? AND ? "
                  + "GROUP BY m.item_id, m.name, m.category ORDER BY qty DESC", from, to, 4);
    }

    public List<Object[]> getSalesByEmployee(LocalDate from, LocalDate to) throws DatabaseException {
        return rows("SELECT u.full_name, COUNT(o.order_id), ROUND(SUM(o.total),2) "
                  + "FROM orders o JOIN users u ON o.employee_id = u.user_id "
                  + "WHERE o.status='PAID' AND DATE(o.order_date) BETWEEN ? AND ? "
                  + "GROUP BY u.user_id, u.full_name ORDER BY SUM(o.total) DESC", from, to, 3);
    }

    private List<Object[]> rows(String sql, LocalDate from, LocalDate to, int cols) throws DatabaseException {
        List<Object[]> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, from.toString());
            ps.setString(2, to.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[cols];
                    for (int i = 0; i < cols; i++) row[i] = rs.getObject(i + 1);
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل التقرير.", e);
        }
        return list;
    }
}
