
package com.restaurant.dao;

import com.restaurant.exception.DatabaseException;
import com.restaurant.model.ChatMessage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {

    private Connection conn() throws DatabaseException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * إرسال رسالة جديدة.
     * recipientId = null تعني رسالة جماعية.
     */
    public void sendMessage(int senderId, Integer recipientId, String text)
            throws DatabaseException {

        String sql = "INSERT INTO messages "
                + "(sender_id, recipient_id, message_text) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {

            ps.setInt(1, senderId);

            if (recipientId == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, recipientId);
            }

            ps.setString(3, text.trim());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("فشل إرسال الرسالة.", e);
        }
    }

    /**
     * تحميل رسائل المحادثة الجماعية.
     */
    public List<ChatMessage> getGroupMessages() throws DatabaseException {

        List<ChatMessage> messages = new ArrayList<>();

        String sql = "SELECT m.*, u.full_name "
                + "FROM messages m "
                + "JOIN users u ON m.sender_id = u.user_id "
                + "WHERE m.recipient_id IS NULL "
                + "ORDER BY m.message_id ASC";

        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                messages.add(mapMessage(rs));
            }

        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل رسائل المجموعة.", e);
        }

        return messages;
    }

    /**
     * تحميل الرسائل الخاصة بين مستخدمين.
     */
    public List<ChatMessage> getPrivateMessages(int userId1, int userId2)
            throws DatabaseException {

        List<ChatMessage> messages = new ArrayList<>();

        String sql = "SELECT m.*, u.full_name "
                + "FROM messages m "
                + "JOIN users u ON m.sender_id = u.user_id "
                + "WHERE (m.sender_id = ? AND m.recipient_id = ?) "
                + "OR (m.sender_id = ? AND m.recipient_id = ?) "
                + "ORDER BY m.message_id ASC";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {

            ps.setInt(1, userId1);
            ps.setInt(2, userId2);
            ps.setInt(3, userId2);
            ps.setInt(4, userId1);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    messages.add(mapMessage(rs));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("فشل تحميل المحادثة الخاصة.", e);
        }

        return messages;
    }
    

/**
 * حساب عدد الرسائل الخاصة غير المقروءة.
 */
public int getUnreadCount(int userId, int otherUserId)
        throws DatabaseException {

    String sql = "SELECT COUNT(*) "
            + "FROM messages m "
            + "WHERE m.sender_id = ? "
            + "AND m.recipient_id = ? "
            + "AND NOT EXISTS ("
            + " SELECT 1 FROM message_reads r "
            + " WHERE r.message_id = m.message_id "
            + " AND r.user_id = ?"
            + ")";

    try (PreparedStatement ps = conn().prepareStatement(sql)) {

        ps.setInt(1, otherUserId);
        ps.setInt(2, userId);
        ps.setInt(3, userId);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }

    } catch (SQLException e) {
        throw new DatabaseException(
                "فشل حساب الرسائل الخاصة غير المقروءة.", e);
    }
}

/**
 * حساب عدد الرسائل الجماعية غير المقروءة.
 */
public int getUnreadGroupCount(int userId)
        throws DatabaseException {

    String sql = "SELECT COUNT(*) "
            + "FROM messages m "
            + "WHERE m.recipient_id IS NULL "
            + "AND m.sender_id != ? "
            + "AND NOT EXISTS ("
            + " SELECT 1 FROM message_reads r "
            + " WHERE r.message_id = m.message_id "
            + " AND r.user_id = ?"
            + ")";

    try (PreparedStatement ps = conn().prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setInt(2, userId);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }

    } catch (SQLException e) {
        throw new DatabaseException(
                "فشل حساب الرسائل الجماعية غير المقروءة.", e);
    }
}

/**
 * تسجيل رسائل المحادثة كمقروءة.
 * otherUserId = null تعني المحادثة الجماعية.
 */
public void markAsRead(int userId, Integer otherUserId)
        throws DatabaseException {

    String sql;

    if (otherUserId == null) {

        sql = "INSERT OR IGNORE INTO message_reads "
                + "(message_id, user_id) "
                + "SELECT message_id, ? "
                + "FROM messages "
                + "WHERE recipient_id IS NULL "
                + "AND sender_id != ?";

    } else {

        sql = "INSERT OR IGNORE INTO message_reads "
                + "(message_id, user_id) "
                + "SELECT message_id, ? "
                + "FROM messages "
                + "WHERE sender_id = ? "
                + "AND recipient_id = ?";
    }

    try (PreparedStatement ps = conn().prepareStatement(sql)) {

        ps.setInt(1, userId);

        if (otherUserId == null) {
            ps.setInt(2, userId);
        } else {
            ps.setInt(2, otherUserId);
            ps.setInt(3, userId);
        }

        ps.executeUpdate();

    } catch (SQLException e) {
        throw new DatabaseException(
                "فشل تسجيل الرسائل كمقروءة.", e);
    }
}


    /**
     * تحويل سجل قاعدة البيانات إلى ChatMessage.
     */
    private ChatMessage mapMessage(ResultSet rs) throws SQLException {

        int recipient = rs.getInt("recipient_id");

        Integer recipientId = rs.wasNull() ? null : recipient;

        return new ChatMessage(
                rs.getInt("message_id"),
                rs.getInt("sender_id"),
                rs.getString("full_name"),
                recipientId,
                rs.getString("message_text"),
                rs.getString("sent_at")
        );
    }
}
