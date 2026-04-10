package com.classroom.common.message;

import java.io.Serializable;

/**
 * Abstract base class for all messages exchanged between server and clients.
 * Every subclass must be Serializable and declare a unique {@link MessageType}.
 */
public abstract class ClassroomMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long timestamp;
    private String senderId;

    protected ClassroomMessage() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Returns the type of this message, used for routing on the receiver side.
     *
     * @return the {@link MessageType} enum constant for this message
     */
    public abstract MessageType getType();

    public long getTimestamp() {
        return timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    @Override
    public String toString() {
        return "[" + getType() + " | sender=" + senderId + " | ts=" + timestamp + "]";
    }
}
