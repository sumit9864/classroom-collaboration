# PROJECT_CONTEXT.md
# LAN-Based Classroom Collaboration System
> **Read this file completely before writing any code. This is the single source of truth for the entire project.**

---

## 1. Project Overview

This is a **desktop application** built in Java that enables a teacher (host/server) to share content — PowerPoint slides, live whiteboard drawings, annotations, and code snippets — with students (clients) connected on the same **Ethernet LAN**. There is no internet dependency, no cloud, no audio, and no video streaming of any kind.

The system is designed for **computer lab environments** where students struggle to see the teacher's screen. The teacher launches a server session; students connect by entering the server's IP address and a session password. All content is pushed from server to clients in real time over TCP.

---

## 2. Constraints (Hard Limits — Never Violate These)

- **LAN only** — TCP over Ethernet. No Wi-Fi, no internet, no cloud APIs.
- **No audio or video** — Do not implement, suggest, or scaffold any audio/video streaming.
- **No extra libraries** — Only the libraries listed in Section 3 are permitted. Do not add any new Maven dependencies without explicit instruction.
- **No web frameworks** — No Spring, no Jakarta EE, no Vert.x, no Netty. Use raw `java.net` sockets only.
- **No cloud SDKs** — No AWS, GCP, Firebase, or any remote service client.
- **JavaFX only for UI** — Do not use Swing, AWT, or any other GUI toolkit.
- **Java 17 only** — Do not use preview features or APIs introduced after Java 17.
- **Windows primary target** — Design for Windows 10/11 first. Cross-platform compatibility is preferred but not required.

---

## 3. Full Technology Stack (Exact Versions)

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java (JDK) | **17** (LTS) |
| GUI Framework | JavaFX | **17.0.2** (separate SDK, not bundled with JDK) |
| PPT Processing | Apache POI | **5.2.3** |
| Build Tool | Maven | **3.9+** |
| IDE | IntelliJ IDEA | Any recent version |
| UI Designer | Scene Builder | **17** |
| Version Control | Git | Any recent version |
| Target OS | Windows | **10 / 11** (primary) |

**Why Maven over Gradle:** Maven's declarative XML and stable dependency resolution make it easier for AI tools to generate correct `pom.xml` files without ambiguity. Maven's plugin ecosystem for JavaFX (`javafx-maven-plugin`) is also well-documented and stable.

---

## 4. Package Structure (Strict — Never Deviate)

```
com.classroom.server      → All server-side networking and session management classes
com.classroom.client      → All client-side networking and connection management classes
com.classroom.common      → Shared models, message types, serializable DTOs, utilities
com.classroom.ui          → All JavaFX controllers, FXML-linked classes, UI helpers
com.classroom.ui.server   → JavaFX controllers for the teacher/server UI
com.classroom.ui.client   → JavaFX controllers for the student/client UI
```

**Root package:** `com.classroom`
**Never place classes outside these packages.**

---

## 5. Phase Breakdown

| Phase | Title | One-Line Description |
|-------|-------|----------------------|
| **1** | Project Setup & Core Networking | Maven project scaffold, folder structure, `pom.xml`, server/client socket foundation, serializable message protocol |
| **2** | Authentication Module | Teacher sets session password; students authenticate before receiving content; server-client handshake |
| **3** | Whiteboard & Annotation Module | Teacher draws on a canvas; strokes serialized and broadcast to all connected clients in real time |
| **4** | PPT Sharing Module | Teacher loads a `.pptx` file; Apache POI converts slides to images; images sent to clients slide by slide |
| **5** | Code Sharing Module | Teacher types/pastes code; code text broadcast to clients with syntax highlighting (no execution) |
| **6** | JavaFX UI Integration | Full FXML-based UI for both teacher and student views wired to all functional modules |
| **7** | Testing, Bug Fixes & Final Integration | End-to-end testing on LAN, edge case handling, error dialogs, packaging as runnable JAR |

---

## 6. Overall Project Flow

```
TEACHER SIDE (Server)                          STUDENT SIDE (Client)
─────────────────────                          ────────────────────
1. Launch app → choose "Host Session"          1. Launch app → choose "Join Session"
2. Set port + session password                 2. Enter teacher's IP, port, password
3. ClassroomServer binds ServerSocket          3. ClassroomClient connects via Socket
4. Waits for connections (per-client thread)   4. Authenticates with server
5. Broadcasts content messages:                5. Receives messages in listener thread:
   - WhiteboardMessage (strokes)                  - Renders whiteboard strokes
   - SlideMessage (image bytes)                   - Displays slide image
   - CodeMessage (code string)                    - Shows code panel
   - AnnotationMessage (overlay data)             - Renders annotations
6. Teacher UI reflects live state              6. Student UI updates in real time
```

**Message flow:** All messages implement `ClassroomMessage` (Serializable). The server reads a message from the teacher UI thread, wraps it in the appropriate subtype, and writes it to every connected client's `ObjectOutputStream`.

---

## 7. Coding Conventions

### Naming
| Element | Convention | Example |
|---------|-----------|---------|
| Classes | PascalCase | `ClassroomServer`, `WhiteboardMessage` |
| Interfaces | PascalCase, noun or adjective | `MessageHandler`, `Broadcastable` |
| Methods | camelCase, verb-first | `sendMessage()`, `handleClient()` |
| Variables | camelCase | `clientSocket`, `sessionPassword` |
| Constants | UPPER_SNAKE_CASE | `DEFAULT_PORT`, `MAX_CLIENTS` |
| Packages | all lowercase, dot-separated | `com.classroom.server` |
| FXML files | PascalCase with "View" suffix | `TeacherDashboardView.fxml` |
| Controllers | PascalCase with "Controller" suffix | `TeacherDashboardController` |
| Enum values | UPPER_SNAKE_CASE | `MessageType.WHITEBOARD_STROKE` |

### Code Style
- **Indentation:** 4 spaces (no tabs)
- **Line length:** Max 120 characters
- **Braces:** Opening brace on the same line (K&R style)
- **Blank lines:** One blank line between methods; two between top-level class sections
- **JavaDoc:** Required on all public classes and public methods
- **Null handling:** Use `Optional<T>` for nullable return values; never return raw `null` from public methods
- **Exception handling:** Never swallow exceptions silently — always log or rethrow
- **Logging:** Use `java.util.logging.Logger` (no SLF4J or Log4j — not in the dependency list)
- **TODO markers:** Incomplete methods must be marked `// TODO: [Phase X] – description`

### JavaFX Conventions
- Every FXML controller must implement `Initializable` or use `@FXML initialize()` method
- UI updates that result from background threads must use `Platform.runLater()`
- Never block the JavaFX Application Thread with network I/O
- FXML files live in `src/main/resources/fxml/`
- CSS files live in `src/main/resources/css/`

---

## 8. What Copilot Must NOT Do

1. **Do not add audio or video features** — not even stubs or placeholder classes.
2. **Do not add Maven dependencies** not listed in this document or the current phase architecture.
3. **Do not use Swing or AWT** — JavaFX only.
4. **Do not use Spring, Netty, or any framework** — raw `java.net` sockets only.
5. **Do not implement features from future phases** in the current phase — keep phases strictly separated.
6. **Do not silently change the architecture** — if a deviation is needed, log it immediately in `DEVIATION_LOG.md`.
7. **Do not create classes outside the defined package structure.**
8. **Do not leave methods empty** — use `// TODO: [Phase X]` markers instead.
9. **Do not hardcode IP addresses** — always read from `config.properties` or accept as runtime input.
10. **Do not use Java modules (JPMS `module-info.java`)** unless explicitly instructed — this project does not use the module system beyond what Maven/JavaFX require.

---

## 9. How Copilot Should Handle Uncertainty

- **Ambiguous design decision:** Choose the **simpler** option. Log the decision in `DEVIATION_LOG.md` immediately.
- **Missing specification:** Do not invent features. Implement a stub with a `// TODO: [Phase X] – awaiting specification` comment and log it.
- **Conflicting requirements:** Prefer the requirement stated in the **current phase architecture file** over general instructions in this file. Log the conflict.
- **Compilation errors from dependencies:** Check `pom.xml` versions first. Do not upgrade or downgrade versions without logging it.
- **Platform-specific behavior:** Default to the Windows 10/11 behavior. Log if a cross-platform workaround is applied.

**Copilot must update `DEVIATION_LOG.md` immediately after any deviation — not at the end of the session.**

---

## 10. File Reference Map

| File | Purpose |
|------|---------|
| `PROJECT_CONTEXT.md` | This file — master context, always read first |
| `PHASE_1_ARCHITECTURE.md` | Detailed spec for Phase 1 |
| `PHASE_2_ARCHITECTURE.md` | Detailed spec for Phase 2 (created before Phase 2 begins) |
| `PHASE_3_ARCHITECTURE.md` | Detailed spec for Phase 3 |
| `PHASE_4_ARCHITECTURE.md` | Detailed spec for Phase 4 |
| `PHASE_5_ARCHITECTURE.md` | Detailed spec for Phase 5 |
| `PHASE_6_ARCHITECTURE.md` | Detailed spec for Phase 6 |
| `PHASE_7_ARCHITECTURE.md` | Detailed spec for Phase 7 |
| `DEVIATION_LOG.md` | Running log of all architectural deviations |
| `COPILOT_INSTRUCTIONS.md` | Behavioral rules for Copilot |
| `pom.xml` | Maven build file with all locked dependencies |
| `src/main/resources/config.properties` | Runtime configuration (port, max clients) |
