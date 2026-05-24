package com.chatapp.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a chat message transmitted between client and server.
 * Uses a simple pipe-delimited protocol: TYPE|SENDER|CONTENT|TIMESTAMP
 */
public class ChatMessage implements Serializable {

    public enum Type {
        USER,       // Regular chat message
        JOIN,       // User joined notification
        LEAVE,      // User left notification
        SERVER,     // Server announcement
        HISTORY     // Historical message on connect
    }

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Type type;
    private final String sender;
    private final String content;
    private final String timestamp;

    public ChatMessage(Type type, String sender, String content) {
        this.type = type;
        this.sender = sender;
        this.content = content;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    // Used when reconstructing from wire format
    public ChatMessage(Type type, String sender, String content, String timestamp) {
        this.type = type;
        this.sender = sender;
        this.content = content;
        this.timestamp = timestamp;
    }

    /**
     * Serialize to wire format: TYPE|SENDER|CONTENT|TIMESTAMP
     */
    public String toWire() {
        return type.name() + "|" + escape(sender) + "|" + escape(content) + "|" + timestamp;
    }

    /**
     * Deserialize from wire format.
     */
    public static ChatMessage fromWire(String wire) {
        String[] parts = wire.split("\\|", 4);
        if (parts.length < 4) {
            return new ChatMessage(Type.SERVER, "Server", wire);
        }
        Type t = Type.valueOf(parts[0]);
        String sender = unescape(parts[1]);
        String content = unescape(parts[2]);
        String timestamp = parts[3];
        return new ChatMessage(t, sender, content, timestamp);
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n");
    }

    private static String unescape(String s) {
        return s.replace("\\n", "\n").replace("\\|", "|").replace("\\\\", "\\");
    }

    // --- Getters ---

    public Type getType() { return type; }
    public String getSender() { return sender; }
    public String getContent() { return content; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + sender + ": " + content;
    }
}
