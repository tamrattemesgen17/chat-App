package com.chatapp.client;

import com.chatapp.model.ChatMessage;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Manages the TCP connection to the server.
 * Sends messages and listens for incoming messages on a background thread.
 */
public class ServerConnection {

    private final String host;
    private final int port;
    private final String username;
    private final Consumer<ChatMessage> onMessage;
    private final Runnable onDisconnect;

    private Socket socket;
    private PrintWriter out;
    private volatile boolean running = false;

    public ServerConnection(String host, int port, String username,
                            Consumer<ChatMessage> onMessage, Runnable onDisconnect) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.onMessage = onMessage;
        this.onDisconnect = onDisconnect;
    }

    /**
     * Opens the connection and starts the listener thread.
     */
    public void connect() throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);

        // First line sent is the username
        out.println(username);

        running = true;

        Thread listenerThread = new Thread(this::listenLoop, "chat-listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    /**
     * Continuously reads lines from the server and dispatches them as ChatMessages.
     */
    private void listenLoop() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while (running && (line = in.readLine()) != null) {
                ChatMessage msg = ChatMessage.fromWire(line);
                onMessage.accept(msg);
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("[Client] Disconnected from server: " + e.getMessage());
            }
        } finally {
            running = false;
            onDisconnect.run();
        }
    }

    /**
     * Sends a chat message to the server.
     */
    public void send(ChatMessage msg) {
        if (out != null && running) {
            out.println(msg.toWire());
        }
    }

    /**
     * Cleanly closes the connection.
     */
    public void disconnect() {
        running = false;
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public boolean isConnected() {
        return running;
    }
}
