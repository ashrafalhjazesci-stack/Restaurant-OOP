package com.restaurant.dao;

import com.restaurant.exception.DatabaseException;
import com.restaurant.model.Admin;
import com.restaurant.model.Employee;
import com.restaurant.model.Role;
import com.restaurant.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDao implements CrudDao<User> {

    private Connection conn() throws DatabaseException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /** ينشئ الصنف الفرعي الصحيح (Admin / Employee) من سجل قاعدة البيانات. */
    private User map(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String name = rs.getString("full_name");
        String phone = rs.getString("phone");
        String username = rs.getString("username");
        String password = rs.getString("password");
        boolean active = rs.getInt("active") == 1;
        Role role = Role.valueOf(rs.getString("role"));
        return role == Role.ADMIN
                ? new Admin(id, name, phone, username, password, active)
                : new Employee(id, name, phone, username, password, active);
    }

    public User findByUsername(String username) throws DatabaseException {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل بيانات المستخدم.", e);
        }
    }

    public boolean usernameExists(String username, int excludeId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? AND user_id <> ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل التحقق من اسم المستخدم.", e);
        }
    }

    @Override
    public void insert(User u) throws DatabaseException {
        String sql = "INSERT INTO users (full_name, phone, username, password, role, active) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getPhone());
            ps.setString(3, u.getUsername());
            ps.setString(4, u.getPassword());
            ps.setString(5, u.getRole().name());
            ps.setInt(6, u.isActive() ? 1 : 0);
            ps.executeUpdate();
            u.setId(DatabaseConnection.lastInsertId(conn()));
        } catch (SQLException e) {
            throw new DatabaseException("فشل إضافة المستخدم.", e);
        }
    }

    @Override
    public void update(User u) throws DatabaseException {
        String sql = "UPDATE users SET full_name=?, phone=?, username=?, password=?, role=?, active=? WHERE user_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getPhone());
            ps.setString(3, u.getUsername());
            ps.setString(4, u.getPassword());
            ps.setString(5, u.getRole().name());
            ps.setInt(6, u.isActive() ? 1 : 0);
            ps.setInt(7, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("فشل تعديل بيانات المستخدم.", e);
        }
    }

    /** الموظف الذي سجّل طلبات سابقة يتم تعطيله بدل حذفه، للحفاظ على سجل المبيعات. */
    @Override
    public void delete(int id) throws DatabaseException {
        try (PreparedStatement check = conn().prepareStatement(
                "SELECT COUNT(*) FROM orders WHERE employee_id = ?")) {
            check.setInt(1, id);
            boolean hasOrders;
            try (ResultSet rs = check.executeQuery()) {
                rs.next();
                hasOrders = rs.getInt(1) > 0;
            }
            String sql = hasOrders
                    ? "UPDATE users SET active = 0 WHERE user_id = ?"
                    : "DELETE FROM users WHERE user_id = ?";
            try (PreparedStatement ps = conn().prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل حذف المستخدم.", e);
        }
    }

    @Override
    public User findById(int id) throws DatabaseException {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM users WHERE user_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل بيانات المستخدم.", e);
        }
    }

    @Override
    public List<User> findAll() throws DatabaseException {
        List<User> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users WHERE active = 1 ORDER BY user_id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل قائمة المستخدمين.", e);
        }
        return list;
    }
}
