package com.chatapp.server;

import com.chatapp.model.ChatMessage;

import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * Handles a single connected client.
 * Runs on its own thread, reads incoming messages, and broadcasts them.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ChatServer server;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
        ) {
            out = new PrintWriter(
                    new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);

            // First message from client is always the username
            username = in.readLine();
            if (username == null || username.isBlank()) {
                username = "Anonymous";
            }
            username = username.trim();

            System.out.println("[Server] " + username + " connected from " + socket.getInetAddress());

            // Send message history to the newly connected client
            List<ChatMessage> history = server.getHistory();
            for (ChatMessage msg : history) {
                sendRaw(msg.toWire());
            }

            // Notify all clients that a new user joined
            ChatMessage joinMsg = new ChatMessage(ChatMessage.Type.JOIN, "Server",
                    username + " has joined the chat.");
            server.broadcast(joinMsg, this);

            // Register this handler after sending history
            server.register(this);

            // Read messages from this client until they disconnect
            String line;
            while ((line = in.readLine()) != null) {
                ChatMessage msg = ChatMessage.fromWire(line);
                System.out.println("[Server] " + msg);
                server.broadcast(msg, null); // broadcast to everyone including sender
            }

        } catch (IOException e) {
            System.out.println("[Server] Connection lost: " + (username != null ? username : "unknown"));
        } finally {
            server.unregister(this);
            if (username != null) {
                ChatMessage leaveMsg = new ChatMessage(ChatMessage.Type.LEAVE, "Server",
                        username + " has left the chat.");
                server.broadcast(leaveMsg, null);
            }
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    /**
     * Sends a message to this client's output stream.
     */
    public void sendMessage(ChatMessage msg) {
        sendRaw(msg.toWire());
    }

    private void sendRaw(String raw) {
        if (out != null) {
            out.println(raw);
        }
    }

    public String getUsername() {
        return username;
    }
}
