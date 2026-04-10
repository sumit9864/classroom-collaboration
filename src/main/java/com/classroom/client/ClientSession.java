package com.classroom.client;

import com.classroom.common.message.ClassroomMessage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Logger;

/**
 * Holds mutable state for an active client connection to the server.
 */
public class ClientSession {

    private static final Logger LOGGER = Logger.getLogger(ClientSession.class.getName());

    private Socket socket;
    private ObjectInputStream inputStream;
    private ObjectOutputStream outputStream;
    private String serverIp;
    private int serverPort;
    private volatile boolean connected;

    public Socket getSocket() {
        return socket;
    }

    public void setSocket(Socket socket) {
        this.socket = socket;
    }

    public ObjectInputStream getInputStream() {
        return inputStream;
    }

    public void setInputStream(ObjectInputStream inputStream) {
        this.inputStream = inputStream;
    }

    public ObjectOutputStream getOutputStream() {
        return outputStream;
    }

    public void setOutputStream(ObjectOutputStream outputStream) {
        this.outputStream = outputStream;
    }

    public String getServerIp() {
        return serverIp;
    }

    public void setServerIp(String serverIp) {
        this.serverIp = serverIp;
    }

    public int getServerPort() {
        return serverPort;
    }

    public void setServerPort(int serverPort) {
        this.serverPort = serverPort;
    }

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public synchronized void sendMessage(ClassroomMessage message) throws IOException {
        if (!connected || outputStream == null) {
            throw new IOException("Client is not connected to server.");
        }

        outputStream.writeObject(message);
        outputStream.flush();
    }

    public synchronized void close() {
        connected = false;

        try {
            if (inputStream != null) {
                inputStream.close();
            }
        } catch (IOException e) {
            LOGGER.fine("Error closing client input stream: " + e.getMessage());
        }

        try {
            if (outputStream != null) {
                outputStream.close();
            }
        } catch (IOException e) {
            LOGGER.fine("Error closing client output stream: " + e.getMessage());
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            LOGGER.fine("Error closing client socket: " + e.getMessage());
        }
    }
}
