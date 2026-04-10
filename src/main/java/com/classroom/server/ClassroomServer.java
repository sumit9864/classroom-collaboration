package com.classroom.server;

import com.classroom.common.message.ClassroomMessage;
import com.classroom.common.message.MessageType;
import com.classroom.common.util.AppConfig;
import com.classroom.common.util.NetworkUtils;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.logging.Logger;

/**
 * Main server class for Phase 1 networking.
 * Binds a server socket, accepts clients, and starts one handler thread per client.
 */
public class ClassroomServer {

    private static final Logger LOGGER = Logger.getLogger(ClassroomServer.class.getName());

    private final ServerSession serverSession;
    private final int port;
    private final int maxClients;

    private volatile boolean running;
    private ServerSocket serverSocket;

    public ClassroomServer() {
        AppConfig config = AppConfig.getInstance();
        this.port = config.getServerPort();
        this.maxClients = config.getMaxClients();
        this.serverSession = new ServerSession();
        this.running = false;
    }

    public void start() {
        if (running) {
            LOGGER.warning("Server is already running.");
            return;
        }

        if (!NetworkUtils.isValidPort(port)) {
            LOGGER.severe("Configured port is invalid: " + port);
            return;
        }

        try {
            serverSocket = new ServerSocket(port);
            running = true;

            String serverIp = NetworkUtils.getLocalIpAddress();
            LOGGER.info("Server started on " + serverIp + ":" + port);
            LOGGER.info("Waiting for connections...");

            while (running && serverSession.isActive()) {
                Socket clientSocket = serverSocket.accept();

                if (serverSession.getClientCount() >= maxClients) {
                    rejectConnection(clientSocket);
                    continue;
                }

                try {
                    ClientHandler handler = new ClientHandler(clientSocket, serverSession);
                    serverSession.addClient(handler);

                    Thread clientThread = new Thread(handler, "ClientHandler-" + handler.getClientId());
                    clientThread.start();
                } catch (IOException e) {
                    LOGGER.warning("Failed to initialize client handler: " + e.getMessage());
                    closeSocketQuietly(clientSocket);
                }
            }
        } catch (SocketException e) {
            if (running) {
                LOGGER.warning("Server socket error: " + e.getMessage());
            }
        } catch (IOException e) {
            LOGGER.severe("Failed to start server: " + e.getMessage());
        } finally {
            stop();
        }
    }

    public void stop() {
        running = false;
        serverSession.shutdown();

        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                LOGGER.warning("Error closing server socket: " + e.getMessage());
            }
        }

        LOGGER.info("Server stopped.");
    }

    public ServerSession getServerSession() {
        return serverSession;
    }

    public static void main(String[] args) {
        new ClassroomServer().start();
    }

    private void rejectConnection(Socket clientSocket) {
        LOGGER.warning("Rejecting connection: max clients reached (" + maxClients + ").");

        try (ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream())) {
            out.flush();

            ClassroomMessage shutdownMessage = new ClassroomMessage() {
                @Override
                public MessageType getType() {
                    return MessageType.SERVER_SHUTDOWN;
                }
            };
            shutdownMessage.setSenderId("SERVER");

            out.writeObject(shutdownMessage);
            out.flush();
        } catch (IOException e) {
            LOGGER.warning("Failed to send rejection message: " + e.getMessage());
        } finally {
            closeSocketQuietly(clientSocket);
        }
    }

    private void closeSocketQuietly(Socket socket) {
        if (socket == null || socket.isClosed()) {
            return;
        }

        try {
            socket.close();
        } catch (IOException e) {
            LOGGER.fine("Error closing client socket: " + e.getMessage());
        }
    }
}
