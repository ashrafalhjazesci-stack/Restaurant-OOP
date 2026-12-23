package com.restaurant.model;

/**
 * يمثل رسالة نصية داخل نظام المراسلة.
 * recipientId يساوي null إذا كانت الرسالة جماعية.
 */
public class ChatMessage {

    private final int id;
    private final int senderId;
    private final String senderName;
    private final Integer recipientId;
    private final String text;
    private final String sentAt;

    public ChatMessage(int id, int senderId, String senderName,
                       Integer recipientId, String text, String sentAt) {

        this.id = id;
        this.senderId = senderId;
        this.senderName = senderName;
        this.recipientId = recipientId;
        this.text = text;
        this.sentAt = sentAt;
    }

    public int getId() {
        return id;
    }

    public int getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public Integer getRecipientId() {
        return recipientId;
    }

    public String getText() {
        return text;
    }

    public String getSentAt() {
        return sentAt;
    }
}