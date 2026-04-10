package com.classroom.server;

import com.classroom.common.util.AppConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies basic server startup and connectivity for Phase 1.
 */
class ClassroomServerTest {

    private ClassroomServer server;
    private Thread serverThread;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop();
        }

        if (serverThread != null) {
            try {
                serverThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Test
    void testServerBindsSuccessfully() {
        startServerInBackground();

        int testPort = AppConfig.getInstance().getServerPort();
        assertDoesNotThrow(() -> {
            try (Socket socket = new Socket("127.0.0.1", testPort)) {
                assertTrue(socket.isConnected());
            }
        });
    }

    @Test
    void testClientCanConnect() {
        startServerInBackground();

        int testPort = AppConfig.getInstance().getServerPort();
        assertDoesNotThrow(() -> {
            try (Socket socket = new Socket("127.0.0.1", testPort)) {
                assertTrue(socket.isConnected());
            }
        });
    }

    private void startServerInBackground() {
        server = new ClassroomServer();
        serverThread = new Thread(server::start, "ClassroomServer-Test-Thread");
        serverThread.setDaemon(true);
        serverThread.start();

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting for server startup", e);
        }
    }
}
