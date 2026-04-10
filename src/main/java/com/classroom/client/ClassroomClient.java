package com.classroom.client;

import com.classroom.common.message.ClassroomMessage;
import com.classroom.common.message.PingMessage;
import com.classroom.common.util.NetworkUtils;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Logger;

/**
 * Main Phase 1 client entry point.
 * Connects to server, sends an initial ping, and starts background listening.
 */
public class ClassroomClient {

    private static final Logger LOGGER = Logger.getLogger(ClassroomClient.class.getName());

    private final String serverIp;
    private final int serverPort;
    private final ClientSession clientSession;

    public ClassroomClient(String serverIp, int serverPort) {
        this.serverIp = serverIp;
        this.serverPort = serverPort;
        this.clientSession = new ClientSession();
    }

    public void connect() throws IOException {
        if (!NetworkUtils.isValidIpAddress(serverIp)) {
            throw new IOException("Invalid server IP address: " + serverIp);
        }
        if (!NetworkUtils.isValidPort(serverPort)) {
            throw new IOException("Invalid server port: " + serverPort);
        }

        Socket socket = new Socket(serverIp, serverPort);
        clientSession.setSocket(socket);
        clientSession.setServerIp(serverIp);
        clientSession.setServerPort(serverPort);

        // Critical ordering to avoid object stream deadlock.
        ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
        outputStream.flush();
        ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());

        clientSession.setOutputStream(outputStream);
        clientSession.setInputStream(inputStream);
        clientSession.setConnected(true);

        LOGGER.info("Connected to server: " + serverIp + ":" + serverPort);

        sendMessage(new PingMessage());

        Thread listenerThread = new Thread(new ServerListener(clientSession), "ServerListener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    public void disconnect() {
        clientSession.close();
        LOGGER.info("Client disconnected.");
    }

    public void sendMessage(ClassroomMessage message) throws IOException {
        clientSession.sendMessage(message);
    }

    public static void main(String[] args) {
        String ip = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9090;
        int holdSeconds = args.length > 2 ? Integer.parseInt(args[2]) : 10;

        try {
            ClassroomClient client = new ClassroomClient(ip, port);
            client.connect();
            Thread.sleep(Math.max(1, holdSeconds) * 1000L);
            client.disconnect();
        } catch (IOException e) {
            LOGGER.severe("Failed to connect to server: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.warning("Client main thread interrupted: " + e.getMessage());
        }
    }
}
