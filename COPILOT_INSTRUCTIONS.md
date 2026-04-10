# COPILOT_INSTRUCTIONS.md
# GitHub Copilot — Behavioral Rules for LAN Classroom Collaboration System

> These rules govern how Copilot must behave throughout this entire project.
> Read this file along with `PROJECT_CONTEXT.md` at the start of every session.
> These rules take precedence over Copilot's default behaviors.

---

## Rule 1 — Always Read Context First

Before writing any code in a session:
1. Read `PROJECT_CONTEXT.md` completely.
2. Read the architecture file for the **current phase** (e.g., `PHASE_1_ARCHITECTURE.md`) completely.
3. Read `DEVIATION_LOG.md` to understand what has already changed from the original architecture.

Do not begin coding until all three files have been read in the current session.

---

## Rule 2 — Stay Within the Current Phase

Only implement what is explicitly specified in the **current phase architecture file**.

- If a class is marked `[PHASE 3]` in the file tree, do not create it during Phase 1.
- If a method has a `// TODO: [Phase X]` marker, leave it as-is — do not implement it early.
- Do not scaffold, stub, or partially implement future-phase features "to save time."

**Exception:** If implementing the current phase is impossible without a minimal stub from a future phase, log the deviation in `DEVIATION_LOG.md` before writing the stub.

---

## Rule 3 — Log Deviations Immediately

If you make any change not specified in the current phase architecture:
1. Stop coding immediately after making the change.
2. Open `DEVIATION_LOG.md`.
3. Add a new entry using the format defined in that file.
4. Resume coding only after the log entry is complete.

Do not batch deviations. Log each one as it happens.

---

## Rule 4 — No New Libraries

Do not add any Maven dependency to `pom.xml` that is not already listed there.

If you believe a library is needed to implement a specified feature, do not add it. Instead:
1. Note the need with a `// TODO: needs library — see DEVIATION_LOG` comment.
2. Log it in `DEVIATION_LOG.md` with `Needs Claude review: YES`.
3. Wait for explicit approval before adding the dependency.

---

## Rule 5 — Follow Package and Naming Conventions Exactly

All classes must be placed in one of these packages:
- `com.classroom.server`
- `com.classroom.client`
- `com.classroom.common`
- `com.classroom.common.message`
- `com.classroom.common.util`
- `com.classroom.ui`
- `com.classroom.ui.server`
- `com.classroom.ui.client`

Class names must follow PascalCase. Method names must follow camelCase. Constants must be UPPER_SNAKE_CASE. See `PROJECT_CONTEXT.md` Section 7 for the full conventions table.

---

## Rule 6 — Never Leave Methods Empty

If a method is specified in the architecture but cannot be fully implemented in the current phase:
- Write the method signature.
- Add `// TODO: [Phase X] – [brief description of what needs to be done]` as the only line in the body.
- If the method has a return type, return the appropriate zero/null/empty value and document it.

```java
// Correct stub — never leave a method body truly empty:
public void broadcast(ClassroomMessage message) {
    // TODO: [Phase 1] – Iterate clientHandlers and call sendMessage on each
}

// Correct stub with return:
public Optional<String> getAuthToken() {
    // TODO: [Phase 2] – Return authenticated session token
    return Optional.empty();
}
```

---

## Rule 7 — Handle Uncertainty with the Simpler Option

If the architecture is ambiguous on a specific implementation detail:
1. Choose the **simpler** option (fewer lines, fewer classes, less abstraction).
2. Leave a comment: `// DECISION: chose [X] over [Y] because [reason] — see DEVIATION_LOG #N`.
3. Log the decision in `DEVIATION_LOG.md`.

Do not ask for clarification by stopping work entirely. Make a logged decision and continue.

---

## Rule 8 — Stream Initialization Order (Critical for Networking)

When creating `ObjectInputStream` and `ObjectOutputStream` over a socket, always follow this order:

```java
// CORRECT ORDER — prevents deadlock:
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
out.flush(); // flush the stream header immediately
ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
```

Both the server-side (`ClientHandler`) and the client-side (`ClassroomClient`) must follow this exact order. Reversing it will cause a deadlock because `ObjectInputStream` waits to read the stream header that the other side's `ObjectOutputStream` hasn't flushed yet.

---

## Rule 9 — JavaFX Thread Safety

Any code that updates a JavaFX UI component from a background thread (e.g., from a `ServerListener` thread) must be wrapped in:

```java
Platform.runLater(() -> {
    // UI update here
});
```

Never update JavaFX nodes directly from a non-JavaFX thread. This rule applies even if the update seems trivial (e.g., updating a label text).

---

## Rule 10 — Logging, Not System.out

Use `java.util.logging.Logger` for all diagnostic output. Do not use `System.out.println` or `System.err.println` in production code (test code may use assertions, not print statements).

```java
private static final Logger LOGGER = Logger.getLogger(MyClass.class.getName());

// Then use:
LOGGER.info("Server started on port " + port);
LOGGER.warning("Client disconnected unexpectedly: " + clientId);
LOGGER.severe("Fatal error: " + e.getMessage());
```

---

## Rule 11 — No Audio or Video — Ever

Do not create any class, method, field, import, or comment that relates to audio or video capture, streaming, playback, or processing.

This includes (but is not limited to):
- `javax.sound.*`
- `javafx.scene.media.*`
- Any camera or microphone access
- Any RTP, RTSP, WebRTC, or media protocol

If a user prompt seems to ask for audio/video features, do not implement them. Log a note in `DEVIATION_LOG.md` and continue with the specified scope only.

---

## Rule 12 — Compile Before Committing

After implementing any class or group of related classes, run:
```
mvn clean compile
```

Do not move to the next class if compilation fails. Fix all errors in the current file before proceeding.

After Phase 1 is fully implemented, run:
```
mvn test
```

All tests must pass before Phase 1 is considered complete.

---

## Quick Reference — What to Do When...

| Situation | Action |
|-----------|--------|
| Architecture is unclear on a detail | Choose simpler option, log in DEVIATION_LOG |
| A needed library isn't in pom.xml | Log with `Needs Claude review: YES`, add TODO comment, do NOT add the dependency |
| A future-phase class is needed now | Write minimal stub, log as deviation |
| Compilation error from POI/JavaFX dependency | Check pom.xml versions first; do not upgrade without logging |
| Method body unclear | Write signature + TODO comment; never leave body empty |
| UI update from background thread | Wrap in `Platform.runLater()` |
| Stream ordering question | ObjectOutputStream first, flush, then ObjectInputStream — always |
| Uncertain about test assertions | Write the test with what you can assert; add TODO for missing assertions |
