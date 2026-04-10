package com.classroom.server;

import com.classroom.common.message.ClassroomMessage;
import com.classroom.common.message.MessageType;
import com.classroom.common.message.PongMessage;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.logging.Logger;

/**
 * Manages a single connected client on the server side.
 * Reads incoming messages and responds to supported Phase 1 message types.
 */
public class ClientHandler implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName());

    private final Socket socket;
    private final ServerSession serverSession;
    private final String clientId;
    private volatile boolean connected;

    private ObjectOutputStream outputStream;
    private ObjectInputStream inputStream;

    public ClientHandler(Socket socket, ServerSession serverSession) throws IOException {
        this.socket = socket;
        this.serverSession = serverSession;
        this.clientId = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();

        // Critical ordering to avoid stream header deadlock.
        this.outputStream = new ObjectOutputStream(socket.getOutputStream());
        this.outputStream.flush();
        this.inputStream = new ObjectInputStream(socket.getInputStream());
        this.connected = true;
    }

    @Override
    public void run() {
        try {
            while (connected && serverSession.isActive()) {
                Object incoming = inputStream.readObject();
                if (!(incoming instanceof ClassroomMessage message)) {
                    LOGGER.warning("Received unknown object from " + clientId + ". Ignoring.");
                    continue;
                }
                handleMessage(message);
            }
        } catch (EOFException | SocketException e) {
            LOGGER.info("Client disconnected: " + clientId);
        } catch (IOException e) {
            LOGGER.warning("I/O error for client " + clientId + ": " + e.getMessage());
        } catch (ClassNotFoundException e) {
            LOGGER.warning("Received unknown class from client " + clientId + ": " + e.getMessage());
        } finally {
            serverSession.removeClient(this);
            disconnect();
        }
    }

    public synchronized void sendMessage(ClassroomMessage message) {
        if (!connected) {
            return;
        }
        try {
            outputStream.writeObject(message);
            outputStream.flush();
        } catch (IOException e) {
            LOGGER.warning("Failed to send message to " + clientId + ": " + e.getMessage());
            serverSession.removeClient(this);
            disconnect();
        }
    }

    public synchronized void disconnect() {
        if (!connected) {
            return;
        }
        connected = false;

        try {
            if (inputStream != null) {
                inputStream.close();
            }
        } catch (IOException e) {
            LOGGER.fine("Error closing input stream for " + clientId + ": " + e.getMessage());
        }

        try {
            if (outputStream != null) {
                outputStream.close();
            }
        } catch (IOException e) {
            LOGGER.fine("Error closing output stream for " + clientId + ": " + e.getMessage());
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            LOGGER.fine("Error closing socket for " + clientId + ": " + e.getMessage());
        }
    }

    public String getClientId() {
        return clientId;
    }

    private void handleMessage(ClassroomMessage message) {
        MessageType type = message.getType();
        if (type == MessageType.PING) {
            sendMessage(new PongMessage(serverSession.getClientCount()));
            return;
        }

        // TODO: [Phase 2] – Handle additional message types.
        LOGGER.fine("Unhandled message type from " + clientId + ": " + type);
    }
}
