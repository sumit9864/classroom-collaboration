package com.classroom.common.message;

/**
 * Sent by the server in response to a {@link PingMessage}.
 * Confirms active connectivity to the requesting client.
 */
public class PongMessage extends ClassroomMessage {

    private static final long serialVersionUID = 1L;

    private final int connectedClientCount;

    public PongMessage(int connectedClientCount) {
        this.connectedClientCount = connectedClientCount;
    }

    public int getConnectedClientCount() {
        return connectedClientCount;
    }

    @Override
    public MessageType getType() {
        return MessageType.PONG;
    }
}
