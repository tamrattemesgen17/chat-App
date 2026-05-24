# ⬡ Java Chat App

An intermediate-level multi-client chat application built with **Java 17**, **JavaFX 21**, and **Maven**.

## Architecture

```
┌─────────────┐        TCP Sockets        ┌──────────────────┐
│  ChatClient │ ◄────── port 5050 ──────► │   ChatServer     │
│  (JavaFX)   │                           │  (Multi-threaded) │
└─────────────┘                           └──────────────────┘
      ▲  ▲                                        │
      │  └──────────── Multiple clients ──────────┘
      │
  JavaFX GUI
```

## Features

- **Multi-client** — unlimited simultaneous users via `CachedThreadPool`
- **Message history** — last 50 messages replayed to newly joined users
- **Join/Leave notifications** — broadcast to all clients
- **Colored usernames** — each user gets a consistent color across all clients
- **Timestamps** — every message tagged with `HH:mm:ss`
- **Online user list** — live sidebar showing who's connected
- **Custom wire protocol** — `TYPE|SENDER|CONTENT|TIMESTAMP` pipe-delimited format
- **Dark-themed JavaFX UI** — bubble-style messages, own messages right-aligned

## Project Structure

```
java-chat-app/
├── pom.xml
└── src/main/java/com/chatapp/
    ├── model/
    │   └── ChatMessage.java       # Message model + wire protocol
    ├── util/
    │   └── ColorUtil.java         # Username → color assignment
    ├── server/
    │   ├── ChatServer.java        # TCP server, broadcasting, history
    │   └── ClientHandler.java     # Per-client thread
    └── client/
        ├── ChatClientApp.java     # JavaFX app + login screen
        ├── ChatWindow.java        # Main chat UI
        ├── MessageCell.java       # Custom ListCell renderer
        └── ServerConnection.java  # Socket I/O on background thread
```

## Prerequisites

- Java 17+
- Maven 3.8+
- JavaFX 21 (pulled automatically by Maven)

## Build

```bash
mvn clean package
```

This produces:
- `target/chat-server.jar` — fat JAR for the server (no JavaFX needed)
- Classes for the JavaFX client

## Run

### 1. Start the Server

```bash
java -jar target/chat-server.jar
# or on a custom port:
java -jar target/chat-server.jar 6060
```

### 2. Start Client(s)

```bash
mvn javafx:run
```

Open as many client windows as you like. Each needs a unique username.

> **Tip:** To test locally, open 2–3 terminal tabs and run `mvn javafx:run` in each.

## Wire Protocol

Messages are newline-terminated strings:

```
USER|Alice|Hello everyone!|14:23:05
JOIN|Server|Bob has joined the chat.|14:24:00
LEAVE|Server|Bob has left the chat.|14:30:11
```

Fields are pipe-escaped: `\|` for literal pipes, `\\` for backslashes, `\n` for newlines.

## Extending the App

Ideas for taking this further:

- **Private messages** — add a `PRIVATE` message type and route by username
- **Rooms / channels** — server tracks multiple broadcast groups
- **Persistent history** — write messages to SQLite with JDBC
- **File transfer** — add a secondary data socket for binary uploads
- **TLS encryption** — wrap sockets with `SSLSocket`
- **User authentication** — salted password hashes with a users file
