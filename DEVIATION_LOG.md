# DEVIATION_LOG.md
# LAN Classroom Collaboration System — Architectural Deviation Log

> **This file must be updated by GitHub Copilot immediately after any deviation from the phase architecture.**
> Do not batch deviations — log each one as it happens, during the same session in which it occurred.
> If a deviation is not logged here, it will not be reviewed and may silently break a future phase.

---

## How to Use This Log

A **deviation** is any of the following:
- Adding a class, method, or field not specified in the current phase architecture
- Removing or renaming a class, method, or field that was specified
- Adding a Maven dependency not listed in `PROJECT_CONTEXT.md`
- Changing a package name from the convention defined in `PROJECT_CONTEXT.md`
- Using a design pattern or approach different from what the architecture specifies
- Changing a method signature from what is documented
- Implementing anything from a future phase early
- Choosing a different default value for a configuration property
- Using a Java API not available in Java 17
- Any exception to the coding conventions in `PROJECT_CONTEXT.md`

### Deviation Entry Format

Copy and fill in this template for every deviation:

```
## Deviation #[N] — [YYYY-MM-DD]

**File affected:** [FullyQualified.ClassName or filename]
**Phase in progress:** [Phase number]
**What was changed:** [One to three sentences describing exactly what was added, removed, or changed]
**Reason for change:** [Why the deviation was necessary — compilation error, design conflict, missing spec, etc.]
**Impact on architecture:** [What downstream classes, phases, or behaviors this might affect]
**Needs Claude review:** [YES / NO]
```

`Needs Claude review: YES` should be set when:
- A dependency was added or upgraded
- A class interface changed in a way that affects other classes
- A phase boundary was crossed (future-phase code was written)
- The deviation contradicts a hard constraint in `PROJECT_CONTEXT.md`

`Needs Claude review: NO` is appropriate for:
- Minor implementation choices (e.g., chose `ArrayList` over `LinkedList` for internal storage)
- Added a private helper method not specified but needed for the specified public method
- Used a slightly different log message wording

---

## Log Entries

## Deviation #1 — 2026-04-10

**File affected:** com.classroom.client.ClassroomClient
**Phase in progress:** 1
**What was changed:** Extended `ClassroomClient.main()` to accept an optional third argument (`holdSeconds`) and keep the process alive briefly before disconnecting, so the listener thread can log the `PONG` response reliably.
**Reason for change:** Without a short hold, the JVM process exited immediately after `connect()`, often terminating before `ServerListener` could print the required `PONG received` verification log.
**Impact on architecture:** No protocol, dependency, or package changes. This only affects CLI runtime behavior of the Phase 1 main entry path and improves observability for checklist validation.
**Needs Claude review:** NO

---

## Review Status

| Deviation # | Date | File | Claude Reviewed | Resolution |
|-------------|------|------|-----------------|------------|
| — | — | — | — | — |

*This table is updated when Claude reviews flagged deviations.*
