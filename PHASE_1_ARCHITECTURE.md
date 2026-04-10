# PHASE_1_ARCHITECTURE.md
# Phase 1 — Project Setup, Folder Structure, Build Config & Core Networking Foundation

> **Read `PROJECT_CONTEXT.md` fully before reading this file.**
> This document specifies everything Copilot must implement in Phase 1 and nothing more.

---

## Phase 1 Goal

At the end of Phase 1, the following must be true:
1. The Maven project compiles with `mvn clean compile` — zero errors, zero warnings.
2. A `ClassroomServer` can be started; it binds to a port and accepts multiple client connections simultaneously (one thread per client).
3. A `ClassroomClient` can connect to the server, exchange a simple `PingMessage`, and receive a `PongMessage` back.
4. All message classes are serializable and pass over `ObjectInputStream` / `ObjectOutputStream` without error.
5. The `config.properties` file is read correctly by both server and client at startup.
6. No JavaFX UI exists yet — everything is verified via console/log output only.

---

## 1. Complete Project Folder & File Tree

> This tree shows the **entire project across all phases**. In Phase 1, only the files marked `[PHASE 1]` are created. Files for future phases are shown so Copilot knows where things will go — do not create them now.

```
classroom-collaboration/
│
├── pom.xml                                          [PHASE 1]
├── PROJECT_CONTEXT.md                               [PHASE 1]
├── PHASE_1_ARCHITECTURE.md                          [PHASE 1]
├── DEVIATION_LOG.md                                 [PHASE 1]
├── COPILOT_INSTRUCTIONS.md                          [PHASE 1]
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── classroom/
│   │   │           │
│   │   │           ├── common/                      ← Shared across server & client
│   │   │           │   ├── message/
│   │   │           │   │   ├── ClassroomMessage.java        [PHASE 1]
│   │   │           │   │   ├── MessageType.java             [PHASE 1]
│   │   │           │   │   ├── PingMessage.java             [PHASE 1]
│   │   │           │   │   ├── PongMessage.java             [PHASE 1]
│   │   │           │   │   ├── AuthRequestMessage.java      [PHASE 2]
│   │   │           │   │   ├── AuthResponseMessage.java     [PHASE 2]
│   │   │           │   │   ├── WhiteboardMessage.java       [PHASE 3]
│   │   │           │   │   ├── AnnotationMessage.java       [PHASE 3]
│   │   │           │   │   ├── SlideMessage.java            [PHASE 4]
│   │   │           │   │   └── CodeMessage.java             [PHASE 5]
│   │   │           │   │
│   │   │           │   └── util/
│   │   │           │       ├── AppConfig.java               [PHASE 1]
│   │   │           │       └── NetworkUtils.java            [PHASE 1]
│   │   │           │
│   │   │           ├── server/
│   │   │           │   ├── ClassroomServer.java             [PHASE 1]
│   │   │           │   ├── ClientHandler.java               [PHASE 1]
│   │   │           │   ├── ServerSession.java               [PHASE 1]
│   │   │           │   ├── AuthManager.java                 [PHASE 2]
│   │   │           │   ├── WhiteboardBroadcaster.java       [PHASE 3]
│   │   │           │   ├── SlideBroadcaster.java            [PHASE 4]
│   │   │           │   └── CodeBroadcaster.java             [PHASE 5]
│   │   │           │
│   │   │           ├── client/
│   │   │           │   ├── ClassroomClient.java             [PHASE 1]
│   │   │           │   ├── ServerListener.java              [PHASE 1]
│   │   │           │   ├── ClientSession.java               [PHASE 1]
│   │   │           │   └── MessageDispatcher.java           [PHASE 2]
│   │   │           │
│   │   │           └── ui/
│   │   │               ├── MainApp.java                     [PHASE 6]
│   │   │               ├── server/
│   │   │               │   ├── TeacherDashboardController.java  [PHASE 6]
│   │   │               │   ├── WhiteboardController.java        [PHASE 6]
│   │   │               │   ├── SlideController.java             [PHASE 6]
│   │   │               │   └── CodeController.java              [PHASE 6]
│   │   │               └── client/
│   │   │                   ├── StudentDashboardController.java  [PHASE 6]
│   │   │                   └── ContentViewController.java       [PHASE 6]
│   │   │
│   │   └── resources/
│   │       ├── config.properties                    [PHASE 1]
│   │       ├── fxml/
│   │       │   ├── TeacherDashboardView.fxml        [PHASE 6]
│   │       │   ├── StudentDashboardView.fxml        [PHASE 6]
│   │       │   ├── WhiteboardView.fxml              [PHASE 6]
│   │       │   ├── SlideView.fxml                   [PHASE 6]
│   │       │   └── CodeView.fxml                    [PHASE 6]
│   │       └── css/
│   │           └── application.css                  [PHASE 6]
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── classroom/
│                   ├── common/
│                   │   └── message/
│                   │       └── MessageSerializationTest.java   [PHASE 1]
│                   └── server/
│                       └── ClassroomServerTest.java            [PHASE 1]
```

---

## 2. `pom.xml` — Complete Maven Build File

Create this file at the project root. All versions are locked — do not modify them without logging a deviation.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.classroom</groupId>
    <artifactId>classroom-collaboration</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>
    <name>LAN Classroom Collaboration System</name>
    <description>LAN-based real-time classroom content sharing system</description>

    <properties>
        <java.version>17</java.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <javafx.version>17.0.2</javafx.version>
        <poi.version>5.2.3</poi.version>
        <junit.version>5.9.3</junit.version>
    </properties>

    <dependencies>

        <!-- JavaFX Controls -->
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>${javafx.version}</version>
        </dependency>

        <!-- JavaFX FXML -->
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-fxml</artifactId>
            <version>${javafx.version}</version>
        </dependency>

        <!-- JavaFX Swing interop (for image rendering from POI) -->
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-swing</artifactId>
            <version>${javafx.version}</version>
        </dependency>

        <!-- Apache POI for PPTX processing -->
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi</artifactId>
            <version>${poi.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-ooxml</artifactId>
            <version>${poi.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-scratchpad</artifactId>
            <version>${poi.version}</version>
        </dependency>

        <!-- JUnit 5 for testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>

    </dependencies>

    <build>
        <plugins>

            <!-- Maven Compiler Plugin — enforce Java 17 -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                    <encoding>UTF-8</encoding>
                </configuration>
            </plugin>

            <!-- JavaFX Maven Plugin — for running with JavaFX -->
            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>com.classroom.ui.MainApp</mainClass>
                </configuration>
            </plugin>

            <!-- Maven Surefire Plugin — for running JUnit 5 tests -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.1.2</version>
            </plugin>

            <!-- Maven JAR Plugin — set main class for runnable JAR -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-jar-plugin</artifactId>
                <version>3.3.0</version>
                <configuration>
                    <archive>
                        <manifest>
                            <mainClass>com.classroom.ui.MainApp</mainClass>
                        </manifest>
                    </archive>
                </configuration>
            </plugin>

        </plugins>
    </build>

</project>
```

---

## 3. `config.properties` — Runtime Configuration

**Location:** `src/main/resources/config.properties`

```properties
# LAN Classroom Collaboration System — Runtime Configuration
# Modify these values to match your network environment

# Server (Teacher) Settings
server.port=9090
server.max.clients=30
server.session.timeout.seconds=300

# Client (Student) Settings
# Leave empty; client enters this at runtime via UI or console prompt
client.default.server.ip=

# Logging level: SEVERE, WARNING, INFO, FINE, FINEST
logging.level=INFO
```

---

## 4. Phase 1 Classes — Full Specification

### 4.1 `com.classroom.common.message.MessageType` (Enum)

**File:** `src/main/java/com/classroom/common/message/MessageType.java`

**Purpose:** Identifies the type of every message sent over the network. Used by the server and client to dispatch messages to the correct handler.

**Responsibilities:**
- Enumerate all possible message types across all phases.
- Future-phase types are defined now so the enum doesn't change later (which would break serialization compatibility).

```java
package com.classroom.common.message;

/**
 * Enumerates all message types used in the LAN Classroom Collaboration System.
 * All types are defined upfront to ensure serialization stability across phases.
 */
public enum MessageType {

    // Phase 1 — Networking Foundation
    PING,
    PONG,

    // Phase 2 — Authentication
    AUTH_REQUEST,
    AUTH_RESPONSE,

    // Phase 3 — Whiteboard & Annotation
    WHITEBOARD_STROKE,
    WHITEBOARD_CLEAR,
    ANNOTATION_ADD,
    ANNOTATION_CLEAR,

    // Phase 4 — PPT Sharing
    SLIDE_IMAGE,
    SLIDE_NAVIGATE,

    // Phase 5 — Code Sharing
    CODE_UPDATE,
    CODE_CLEAR,

    // System messages
    CLIENT_CONNECTED,
    CLIENT_DISCONNECTED,
    SERVER_SHUTDOWN
}
```

---

### 4.2 `com.classroom.common.message.ClassroomMessage` (Abstract Class)

**File:** `src/main/java/com/classroom/common/message/ClassroomMessage.java`

**Purpose:** Base class for all network messages. All subclasses must be serializable and include a `MessageType` for routing.

**Responsibilities:**
- Provide a common serializable base for all message types.
- Carry a timestamp for ordering and debugging.
- Define `getType()` as an abstract method so every subclass declares its type explicitly.

**Key Methods:**

| Method | Signature | Description |
|--------|-----------|-------------|
| `getType` | `public abstract MessageType getType()` | Returns the enum type of this message. |
| `getTimestamp` | `public long getTimestamp()` | Returns `System.currentTimeMillis()` captured at construction. |
| `getSenderId` | `public String getSenderId()` | Returns the ID of the sender (set by server or client before sending). |
| `setSenderId` | `public void setSenderId(String id)` | Sets the sender ID. Called by server before broadcast. |

```java
package com.classroom.common.message;

import java.io.Serializable;

/**
 * Abstract base class for all messages exchanged between server and clients.
 * Every subclass must be Serializable and declare a unique {@link MessageType}.
 */
public abstract class ClassroomMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long timestamp;
    private String senderId;

    protected ClassroomMessage() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Returns the type of this message, used for routing on the receiver side.
     * @return the {@link MessageType} enum constant for this message
     */
    public abstract MessageType getType();

    public long getTimestamp() {
        return timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    @Override
    public String toString() {
        return "[" + getType() + " | sender=" + senderId + " | ts=" + timestamp + "]";
    }
}
```

---

### 4.3 `com.classroom.common.message.PingMessage`

**File:** `src/main/java/com/classroom/common/message/PingMessage.java`

**Purpose:** A simple connectivity test message sent by the client to the server immediately after connection. The server responds with a `PongMessage`.

```java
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
```

---

### 4.4 `com.classroom.common.message.PongMessage`

**File:** `src/main/java/com/classroom/common/message/PongMessage.java`

**Purpose:** Sent by the server in response to a `PingMessage`. Confirms the connection is alive.

```java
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
```

---

### 4.5 `com.classroom.common.util.AppConfig`

**File:** `src/main/java/com/classroom/common/util/AppConfig.java`

**Purpose:** Loads and provides access to values in `config.properties`. Singleton. Both server and client use this class at startup.

**Responsibilities:**
- Load `config.properties` from the classpath on first access.
- Provide typed getter methods for each property.
- Log a warning and use defaults if a property is missing.

**Key Methods:**

| Method | Signature | Description |
|--------|-----------|-------------|
| `getInstance` | `public static AppConfig getInstance()` | Returns the singleton instance. |
| `getServerPort` | `public int getServerPort()` | Returns `server.port` as int. Default: `9090`. |
| `getMaxClients` | `public int getMaxClients()` | Returns `server.max.clients` as int. Default: `30`. |
| `getSessionTimeout` | `public int getSessionTimeoutSeconds()` | Returns `server.session.timeout.seconds`. Default: `300`. |
| `getLoggingLevel` | `public String getLoggingLevel()` | Returns `logging.level`. Default: `INFO`. |

```java
package com.classroom.common.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Singleton configuration loader.
 * Reads {@code config.properties} from the classpath and provides typed accessors.
 * Falls back to default values if a property is missing.
 */
public class AppConfig {

    private static final Logger LOGGER = Logger.getLogger(AppConfig.class.getName());
    private static AppConfig instance;

    private final Properties properties = new Properties();

    private AppConfig() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                LOGGER.warning("config.properties not found on classpath. Using defaults.");
                return;
            }
            properties.load(input);
            LOGGER.info("config.properties loaded successfully.");
        } catch (IOException e) {
            LOGGER.severe("Failed to load config.properties: " + e.getMessage());
        }
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public int getServerPort() {
        return Integer.parseInt(properties.getProperty("server.port", "9090"));
    }

    public int getMaxClients() {
        return Integer.parseInt(properties.getProperty("server.max.clients", "30"));
    }

    public int getSessionTimeoutSeconds() {
        return Integer.parseInt(properties.getProperty("server.session.timeout.seconds", "300"));
    }

    public String getLoggingLevel() {
        return properties.getProperty("logging.level", "INFO");
    }
}
```

---

### 4.6 `com.classroom.common.util.NetworkUtils`

**File:** `src/main/java/com/classroom/common/util/NetworkUtils.java`

**Purpose:** Utility methods for network operations shared between server and client.

**Key Methods:**

| Method | Signature | Description |
|--------|-----------|-------------|
| `getLocalIpAddress` | `public static String getLocalIpAddress()` | Returns the machine's LAN IPv4 address (non-loopback). Returns `"127.0.0.1"` if detection fails. |
| `isValidPort` | `public static boolean isValidPort(int port)` | Returns true if port is in range 1024–65535. |
| `isValidIpAddress` | `public static boolean isValidIpAddress(String ip)` | Returns true if the string matches a valid IPv4 pattern. |

```java
package com.classroom.common.util;

import java.net.*;
import java.util.Enumeration;
import java.util.logging.Logger;

/**
 * Utility class for common network operations used by both server and client.
 */
public final class NetworkUtils {

    private static final Logger LOGGER = Logger.getLogger(NetworkUtils.class.getName());

    private NetworkUtils() {
        // Utility class — do not instantiate
    }

    /**
     * Attempts to find the machine's primary LAN IPv4 address.
     * Prefers non-loopback, non-link-local addresses on active interfaces.
     *
     * @return the LAN IP address string, or {@code "127.0.0.1"} if not found
     */
    public static String getLocalIpAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            LOGGER.warning("Failed to determine local IP: " + e.getMessage());
        }
        return "127.0.0.1";
    }

    /**
     * Validates that a port number is in the acceptable range (1024–65535).
     *
     * @param port the port number to validate
     * @return {@code true} if valid
     */
    public static boolean isValidPort(int port) {
        return port >= 1024 && port <= 65535;
    }

    /**
     * Validates that a string represents a valid IPv4 address.
     *
     * @param ip the string to validate
     * @return {@code true} if the string is a valid IPv4 address
     */
    public static boolean isValidIpAddress(String ip) {
        if (ip == null || ip.isBlank()) return false;
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return false;
        try {
            for (String part : parts) {
                int val = Integer.parseInt(part);
                if (val < 0 || val > 255) return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
```

---

### 4.7 `com.classroom.server.ServerSession`

**File:** `src/main/java/com/classroom/server/ServerSession.java`

**Purpose:** Holds the mutable runtime state of the server session. Stores connected client handlers, session status, and provides broadcast functionality.

**Responsibilities:**
- Track all active `ClientHandler` instances in a thread-safe list.
- Provide `broadcast(ClassroomMessage)` to send a message to all connected clients.
- Track total connection count for reporting.

**Key Methods:**

| Method | Signature | Description |
|--------|-----------|-------------|
| `addClient` | `public void addClient(ClientHandler handler)` | Adds a client handler to the active list. |
| `removeClient` | `public void removeClient(ClientHandler handler)` | Removes a handler (called on disconnect). |
| `broadcast` | `public void broadcast(ClassroomMessage message)` | Sends `message` to every connected client. |
| `getClientCount` | `public int getClientCount()` | Returns the number of currently connected clients. |
| `isActive` | `public boolean isActive()` | Returns whether the session is currently running. |
| `shutdown` | `public void shutdown()` | Flags session as inactive and closes all client connections. |

---

### 4.8 `com.classroom.server.ClientHandler`

**File:** `src/main/java/com/classroom/server/ClientHandler.java`

**Purpose:** Manages a single client connection on the server side. Runs on its own thread. Reads messages from the client socket and dispatches them.

**Responsibilities:**
- Own the `ObjectInputStream` and `ObjectOutputStream` for one connected socket.
- Run a read loop on a dedicated thread: read `ClassroomMessage`, dispatch based on `MessageType`.
- Respond to `PING` with `PONG` immediately.
- On socket error or disconnect: call `serverSession.removeClient(this)` and exit.
- Provide `sendMessage(ClassroomMessage)` so `ServerSession.broadcast()` can push content to this client.

**Key Methods:**

| Method | Signature | Description |
|--------|-----------|-------------|
| `run` | `public void run()` | Thread entry point. Reads messages in a loop until disconnected. |
| `sendMessage` | `public void sendMessage(ClassroomMessage message)` | Writes a message to this client's output stream. Synchronized. |
| `disconnect` | `public void disconnect()` | Closes streams and socket cleanly. |
| `getClientId` | `public String getClientId()` | Returns a unique ID for this client (e.g., IP:port string). |

**Implements:** `Runnable`

---

### 4.9 `com.classroom.server.ClassroomServer`

**File:** `src/main/java/com/classroom/server/ClassroomServer.java`

**Purpose:** The main server class. Binds a `ServerSocket` to the configured port, accepts incoming connections, and spawns a `ClientHandler` thread for each.

**Responsibilities:**
- Read port and max clients from `AppConfig`.
- Accept connections in a loop on a dedicated accept-thread.
- Reject connections beyond `maxClients` limit (send a `SERVER_SHUTDOWN` message and close socket).
- Register each accepted client with `ServerSession`.
- Log server IP on startup so the teacher can share it with students.

**Key Methods:**

| Method | Signature | Description |
|--------|-----------|-------------|
| `start` | `public void start()` | Binds the `ServerSocket` and begins accepting connections. Blocks the calling thread. |
| `stop` | `public void stop()` | Calls `serverSession.shutdown()` and closes the `ServerSocket`. |
| `getServerSession` | `public ServerSession getServerSession()` | Returns the current `ServerSession`. |

**Constructor:** `public ClassroomServer()` — reads config from `AppConfig.getInstance()`.

---

### 4.10 `com.classroom.client.ClientSession`

**File:** `src/main/java/com/classroom/client/ClientSession.java`

**Purpose:** Holds state for the client-side session: the socket, streams, connection status, and the server IP/port it's connected to.

**Responsibilities:**
- Store the active `Socket`, `ObjectInputStream`, `ObjectOutputStream`.
- Track connection state (`connected` boolean).
- Provide `sendMessage(ClassroomMessage)` for the client to send messages to the server.

---

### 4.11 `com.classroom.client.ServerListener`

**File:** `src/main/java/com/classroom/client/ServerListener.java`

**Purpose:** Runs on a background thread on the client side. Continuously reads messages from the server and dispatches them.

**Responsibilities:**
- Own the read loop over `ObjectInputStream`.
- On receipt of each `ClassroomMessage`, inspect `getType()` and handle:
  - `PONG` → log the connection confirmation and connected count.
  - Future types → `// TODO: [Phase 2+]` stubs.
- On socket error: update `ClientSession` connection state and stop.

**Implements:** `Runnable`

---

### 4.12 `com.classroom.client.ClassroomClient`

**File:** `src/main/java/com/classroom/client/ClassroomClient.java`

**Purpose:** Main client entry point for Phase 1. Connects to the server, creates streams, sends a `PingMessage`, and starts `ServerListener`.

**Responsibilities:**
- Accept server IP and port as constructor arguments.
- Open a `Socket` connection.
- Initialize `ObjectOutputStream` first (flush immediately), then `ObjectInputStream` — this order is critical to avoid deadlock.
- Send a `PingMessage` immediately after connecting.
- Start `ServerListener` on a daemon thread.

**Key Methods:**

| Method | Signature | Description |
|--------|-----------|-------------|
| `connect` | `public void connect()` | Opens socket, initializes streams, sends PING, starts listener. Throws `IOException` on failure. |
| `disconnect` | `public void disconnect()` | Closes all streams and socket cleanly. |
| `sendMessage` | `public void sendMessage(ClassroomMessage message)` | Writes message to the server output stream. |

---

## 5. Class Interaction Diagram (Phase 1)

```
  TEACHER SIDE                              STUDENT SIDE
  ─────────────                             ────────────
  ClassroomServer                           ClassroomClient
       │                                         │
       │ creates                                 │ creates
       ▼                                         ▼
  ServerSession ◄──── ClientHandler ◄──── Socket (TCP)
  (state store)        (per-client          │
                        thread)              │
                             │               │ reads
                             │               ▼
                        reads/writes    ServerListener
                        ObjectStreams   (background thread)
                             │               │
                             │               │ dispatches
                             ▼               ▼
                        ClassroomMessage  (log/handle PONG)
                        (serialized over wire)
```

**Stream initialization order (critical):**
1. Server side: `new ObjectOutputStream(socket.getOutputStream())` → flush → `new ObjectInputStream(socket.getInputStream())`
2. Client side: `new ObjectOutputStream(socket.getOutputStream())` → flush → `new ObjectInputStream(socket.getInputStream())`
Both sides must write their `ObjectOutputStream` header before reading — failing to do so causes a deadlock.

---

## 6. Test Classes

### 6.1 `MessageSerializationTest`

**File:** `src/test/java/com/classroom/common/message/MessageSerializationTest.java`

**Purpose:** Verifies that all Phase 1 message classes serialize and deserialize correctly through `ObjectOutputStream` / `ObjectInputStream`.

Tests to write:
- `testPingMessageRoundTrip()` — serialize a `PingMessage` to `ByteArrayOutputStream`, deserialize it back, assert type is `PING`.
- `testPongMessageRoundTrip()` — serialize `PongMessage(5)`, deserialize, assert type is `PONG` and `getConnectedClientCount() == 5`.
- `testMessageTimestampSet()` — assert that `getTimestamp()` is non-zero after construction.

### 6.2 `ClassroomServerTest`

**File:** `src/test/java/com/classroom/server/ClassroomServerTest.java`

**Purpose:** Verifies the server can bind and accept a connection.

Tests to write:
- `testServerBindsSuccessfully()` — start `ClassroomServer` on a test port in a separate thread, wait 500ms, assert no exception thrown.
- `testClientCanConnect()` — after server starts, open a plain `Socket` to localhost:testPort, assert connection succeeds.

---

## 7. Step-by-Step Implementation Instructions for Copilot

Follow these steps in order. Do not skip ahead.

**Step 1:** Create the Maven project structure manually:
```
mkdir -p src/main/java/com/classroom/{common/{message,util},server,client,ui/{server,client}}
mkdir -p src/main/resources/{fxml,css}
mkdir -p src/test/java/com/classroom/{common/message,server}
```

**Step 2:** Create `pom.xml` at the project root with the exact content from Section 2.

**Step 3:** Create `src/main/resources/config.properties` with the content from Section 3.

**Step 4:** Create `MessageType.java` — this must exist before any message class is compiled.

**Step 5:** Create `ClassroomMessage.java`.

**Step 6:** Create `PingMessage.java` and `PongMessage.java`.

**Step 7:** Create `AppConfig.java`.

**Step 8:** Create `NetworkUtils.java`.

**Step 9:** Create `ServerSession.java`.

**Step 10:** Create `ClientHandler.java` — references `ServerSession` and `ClassroomMessage`.

**Step 11:** Create `ClassroomServer.java` — references `ClientHandler` and `ServerSession`.

**Step 12:** Create `ClientSession.java`.

**Step 13:** Create `ServerListener.java` — references `ClientSession`.

**Step 14:** Create `ClassroomClient.java` — references `ClientSession` and `ServerListener`.

**Step 15:** Create both test classes.

**Step 16:** Run `mvn clean compile` — fix any compilation errors before proceeding.

**Step 17:** Run `mvn test` — all Phase 1 tests must pass.

---

## 8. Verification Checklist — Phase 1 Complete

Before marking Phase 1 complete, confirm all of the following:

- [ ] `mvn clean compile` exits with `BUILD SUCCESS` and zero errors
- [ ] `mvn test` exits with `BUILD SUCCESS` — all tests pass
- [ ] Running `ClassroomServer.main()` prints the server IP address and "Waiting for connections..." to the console
- [ ] Running `ClassroomClient.main()` with correct IP/port prints "PONG received — X clients connected"
- [ ] `config.properties` is read at startup (verify via log output)
- [ ] Connecting 3 clients simultaneously to the server shows 3 client handler threads active
- [ ] Disconnecting a client removes it from `ServerSession` (verified via log)
- [ ] `DEVIATION_LOG.md` is empty or contains only logged, justified deviations

---

## 9. What Phase 2 Will Build On

Phase 2 will add:
- `AuthRequestMessage` and `AuthResponseMessage` to `com.classroom.common.message`
- `AuthManager` in `com.classroom.server` — validates session passwords
- The client handshake will be extended: after `PING/PONG`, the client sends `AUTH_REQUEST`; the server responds with `AUTH_RESPONSE` (success/failure)
- Unauthenticated clients will not receive any broadcast messages

Do not implement any of this in Phase 1.
