package com.classroom.common.message;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that Phase 1 messages can be serialized and deserialized correctly.
 */
class MessageSerializationTest {

    @Test
    void testPingMessageRoundTrip() throws IOException, ClassNotFoundException {
        PingMessage original = new PingMessage();

        ClassroomMessage restored = roundTrip(original);

        assertNotNull(restored);
        assertEquals(MessageType.PING, restored.getType());
    }

    @Test
    void testPongMessageRoundTrip() throws IOException, ClassNotFoundException {
        PongMessage original = new PongMessage(5);

        ClassroomMessage restored = roundTrip(original);

        assertNotNull(restored);
        assertEquals(MessageType.PONG, restored.getType());
        assertTrue(restored instanceof PongMessage);
        assertEquals(5, ((PongMessage) restored).getConnectedClientCount());
    }

    @Test
    void testMessageTimestampSet() {
        PingMessage pingMessage = new PingMessage();

        assertTrue(pingMessage.getTimestamp() > 0);
    }

    private ClassroomMessage roundTrip(ClassroomMessage message) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
        try (ObjectOutputStream objectOut = new ObjectOutputStream(byteOut)) {
            objectOut.writeObject(message);
            objectOut.flush();
        }

        ByteArrayInputStream byteIn = new ByteArrayInputStream(byteOut.toByteArray());
        try (ObjectInputStream objectIn = new ObjectInputStream(byteIn)) {
            return (ClassroomMessage) objectIn.readObject();
        }
    }
}
