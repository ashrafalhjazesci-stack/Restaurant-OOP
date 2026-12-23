
package com.restaurant.service;

import com.restaurant.dao.MessageDao;
import com.restaurant.exception.DatabaseException;
import com.restaurant.model.ChatMessage;

import java.util.List;

/**
 * خدمة إدارة الرسائل بين المستخدمين.
 */
public class MessageService {

    private final MessageDao messageDao;

    public MessageService() {
        this.messageDao = new MessageDao();
    }

    /**
     * إرسال رسالة جماعية أو خاصة.
     * recipientId = null تعني رسالة جماعية.
     */
    public void sendMessage(int senderId, Integer recipientId, String text)
            throws DatabaseException {

        if (senderId <= 0) {
            throw new IllegalArgumentException("معرّف المرسل غير صحيح.");
        }

        if (recipientId != null && recipientId <= 0) {
            throw new IllegalArgumentException("معرّف المستلم غير صحيح.");
        }

        if (recipientId != null && recipientId == senderId) {
            throw new IllegalArgumentException("لا يمكنك إرسال رسالة إلى نفسك.");
        }

        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("لا يمكن إرسال رسالة فارغة.");
        }

        messageDao.sendMessage(senderId, recipientId, text);
    }

    /**
     * جلب رسائل المجموعة.
     */
    public List<ChatMessage> getGroupMessages()
            throws DatabaseException {

        return messageDao.getGroupMessages();
    }

    /**
     * جلب الرسائل الخاصة بين مستخدمين.
     */
    public List<ChatMessage> getPrivateMessages(int userId1, int userId2)
            throws DatabaseException {

        if (userId1 <= 0 || userId2 <= 0) {
            throw new IllegalArgumentException("معرّف المستخدم غير صحيح.");
        }

        if (userId1 == userId2) {
            throw new IllegalArgumentException("يجب اختيار مستخدم آخر.");
        }

        return messageDao.getPrivateMessages(userId1, userId2);
    }

    // أضف الدوال الثلاث هنا

    /**
     * حساب الرسائل الخاصة غير المقروءة.
     */
    public int getUnreadCount(int userId, int otherUserId)
            throws DatabaseException {

        if (userId <= 0 || otherUserId <= 0 || userId == otherUserId) {
            throw new IllegalArgumentException("معرّف المستخدم غير صحيح.");
        }

        return messageDao.getUnreadCount(userId, otherUserId);
    }

    /**
     * حساب الرسائل الجماعية غير المقروءة.
     */
    public int getUnreadGroupCount(int userId)
            throws DatabaseException {

        if (userId <= 0) {
            throw new IllegalArgumentException("معرّف المستخدم غير صحيح.");
        }

        return messageDao.getUnreadGroupCount(userId);
    }

    /**
     * تسجيل رسائل المحادثة كمقروءة.
     */
    public void markAsRead(int userId, Integer otherUserId)
            throws DatabaseException {

        if (userId <= 0) {
            throw new IllegalArgumentException("معرّف المستخدم غير صحيح.");
        }

        if (otherUserId != null
                && (otherUserId <= 0 || otherUserId == userId)) {
            throw new IllegalArgumentException("معرّف المستخدم غير صحيح.");
        }

        messageDao.markAsRead(userId, otherUserId);
    }
}
