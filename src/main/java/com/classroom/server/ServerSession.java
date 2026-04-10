package com.classroom.server;

import com.classroom.common.message.ClassroomMessage;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * Holds mutable runtime state for an active server session.
 * Manages connected clients and provides broadcast/shutdown operations.
 */
public class ServerSession {

    private static final Logger LOGGER = Logger.getLogger(ServerSession.class.getName());

    private final List<ClientHandler> clientHandlers = new CopyOnWriteArrayList<>();
    private final AtomicInteger totalConnectionCount = new AtomicInteger(0);
    private volatile boolean active = true;

    public void addClient(ClientHandler handler) {
        if (handler == null) {
            LOGGER.warning("Attempted to add null client handler.");
            return;
        }
        clientHandlers.add(handler);
        int total = totalConnectionCount.incrementAndGet();
        LOGGER.info("Client added: " + handler.getClientId() + " | active=" + clientHandlers.size() + " | total=" + total);
    }

    public void removeClient(ClientHandler handler) {
        if (handler == null) {
            return;
        }
        boolean removed = clientHandlers.remove(handler);
        if (removed) {
            LOGGER.info("Client removed: " + handler.getClientId() + " | active=" + clientHandlers.size());
        }
    }

    public void broadcast(ClassroomMessage message) {
        if (message == null) {
            LOGGER.warning("Attempted to broadcast null message.");
            return;
        }
        for (ClientHandler handler : clientHandlers) {
            handler.sendMessage(message);
        }
    }

    public int getClientCount() {
        return clientHandlers.size();
    }

    public boolean isActive() {
        return active;
    }

    public void shutdown() {
        active = false;
        for (ClientHandler handler : clientHandlers) {
            handler.disconnect();
        }
        clientHandlers.clear();
        LOGGER.info("Server session shut down.");
    }
}
