package com.restaurant.dao;

import com.restaurant.exception.DatabaseException;
import com.restaurant.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDao implements CrudDao<MenuItem> {

    private Connection conn() throws DatabaseException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /** ينشئ وجبة أو مشروباً حسب عمود التصنيف. */
    private MenuItem map(ResultSet rs) throws SQLException {
        int id = rs.getInt("item_id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        boolean available = rs.getInt("available") == 1;
        ItemCategory cat = ItemCategory.valueOf(rs.getString("category"));
        if (cat == ItemCategory.MEAL) {
            String portion = rs.getString("portion");
            return new Meal(id, name, price, available,
                    portion == null ? PortionSize.MEDIUM : PortionSize.valueOf(portion));
        }
        return new Drink(id, name, price, available);
    }

    private void fill(PreparedStatement ps, MenuItem item) throws SQLException {
        ps.setString(1, item.getName());
        ps.setString(2, item.getCategory().name());
        ps.setDouble(3, item.getPrice());
        if (item instanceof Meal meal) ps.setString(4, meal.getPortion().name());
        else ps.setNull(4, Types.VARCHAR);
        ps.setInt(5, item.isAvailable() ? 1 : 0);
    }

    @Override
    public void insert(MenuItem item) throws DatabaseException {
        String sql = "INSERT INTO menu_items (name, category, price, portion, available) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fill(ps, item);
            ps.executeUpdate();
            item.setId(DatabaseConnection.lastInsertId(conn()));
        } catch (SQLException e) {
            throw new DatabaseException("فشل إضافة الصنف.", e);
        }
    }

    @Override
    public void update(MenuItem item) throws DatabaseException {
        String sql = "UPDATE menu_items SET name=?, category=?, price=?, portion=?, available=? WHERE item_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fill(ps, item);
            ps.setInt(6, item.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("فشل تعديل الصنف.", e);
        }
    }

    /** الصنف الذي بيع سابقاً يُخفى من القائمة بدل حذفه، للحفاظ على سجل المبيعات. */
    @Override
    public void delete(int id) throws DatabaseException {
        try (PreparedStatement check = conn().prepareStatement(
                "SELECT COUNT(*) FROM order_items WHERE item_id = ?")) {
            check.setInt(1, id);
            boolean sold;
            try (ResultSet rs = check.executeQuery()) {
                rs.next();
                sold = rs.getInt(1) > 0;
            }
            String sql = sold
                    ? "UPDATE menu_items SET available = 0 WHERE item_id = ?"
                    : "DELETE FROM menu_items WHERE item_id = ?";
            try (PreparedStatement ps = conn().prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل حذف الصنف.", e);
        }
    }

    @Override
    public MenuItem findById(int id) throws DatabaseException {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM menu_items WHERE item_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل الصنف.", e);
        }
    }

    @Override
    public List<MenuItem> findAll() throws DatabaseException {
        return query("SELECT * FROM menu_items ORDER BY category DESC, name");
    }

    public List<MenuItem> findAvailable() throws DatabaseException {
        return query("SELECT * FROM menu_items WHERE available = 1 ORDER BY category DESC, name");
    }

    private List<MenuItem> query(String sql) throws DatabaseException {
        List<MenuItem> list = new ArrayList<>();
        try (Statement st = conn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل قائمة الطعام.", e);
        }
        return list;
    }
}
