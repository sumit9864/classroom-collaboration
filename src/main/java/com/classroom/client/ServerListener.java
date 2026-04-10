package com.classroom.client;

import com.classroom.common.message.ClassroomMessage;
import com.classroom.common.message.MessageType;
import com.classroom.common.message.PongMessage;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketException;
import java.util.logging.Logger;

/**
 * Background listener that reads and handles messages from the server.
 */
public class ServerListener implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(ServerListener.class.getName());

    private final ClientSession clientSession;

    public ServerListener(ClientSession clientSession) {
        this.clientSession = clientSession;
    }

    @Override
    public void run() {
        try {
            while (clientSession.isConnected()) {
                Object incoming = clientSession.getInputStream().readObject();
                if (!(incoming instanceof ClassroomMessage message)) {
                    LOGGER.warning("Received unknown object from server. Ignoring.");
                    continue;
                }
                handleMessage(message);
            }
        } catch (EOFException | SocketException e) {
            LOGGER.info("Disconnected from server: " + e.getMessage());
        } catch (IOException e) {
            LOGGER.warning("Server listener I/O error: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            LOGGER.warning("Received unknown message class from server: " + e.getMessage());
        } finally {
            clientSession.setConnected(false);
        }
    }

    private void handleMessage(ClassroomMessage message) {
        MessageType type = message.getType();
        if (type == MessageType.PONG) {
            handlePong((PongMessage) message);
            return;
        }

        // TODO: [Phase 2+] – Handle additional server message types.
        LOGGER.fine("Unhandled server message type: " + type);
    }

    private void handlePong(PongMessage pongMessage) {
        LOGGER.info("PONG received — " + pongMessage.getConnectedClientCount() + " clients connected");
    }
}
