package com.classroom.common.message;

/**
 * Sent by a client to verify connectivity with the server.
 * The server must respond with a {@link PongMessage}.
 */
public class PingMessage extends ClassroomMessage {

    private static final long serialVersionUID = 1L;

    @Override
    public MessageType getType() {
        return MessageType.PING;
    }
}
