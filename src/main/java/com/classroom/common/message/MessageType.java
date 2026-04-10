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
