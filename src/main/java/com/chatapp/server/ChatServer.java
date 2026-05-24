package com.chatapp.server;

import com.chatapp.model.ChatMessage;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Multi-threaded TCP chat server.
 *
 * Usage: java -cp chat-server.jar com.chatapp.server.ChatServer [port]
 * Default port: 5050
 */
public class ChatServer {

    public static final int DEFAULT_PORT = 5050;
    public static final int MAX_HISTORY = 50;  // messages kept for new joiners

    private final int port;
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final List<ChatMessage> history = Collections.synchronizedList(new ArrayList<>());
    private final ExecutorService threadPool = Executors.newCachedThreadPool();

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() {
        System.out.println("╔══════════════════════════════╗");
        System.out.println("║     Java Chat Server v1.0    ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.println("Listening on port " + port + "...\n");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (!serverSocket.isClosed()) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, this);
                threadPool.submit(handler);
            }
        } catch (IOException e) {
            System.err.println("[Server] Fatal error: " + e.getMessage());
        } finally {
            threadPool.shutdown();
        }
    }

    /**
     * Register a client after it has received history.
     */
    public void register(ClientHandler handler) {
        clients.add(handler);
        System.out.println("[Server] Active clients: " + clients.size());
    }

    /**
     * Remove a disconnected client.
     */
    public void unregister(ClientHandler handler) {
        clients.remove(handler);
        System.out.println("[Server] Active clients: " + clients.size());
    }

    /**
     * Broadcast a message to all connected clients.
     *
     * @param msg    The message to send.
     * @param except If non-null, skip this handler (used to avoid double-send).
     */
    public void broadcast(ChatMessage msg, ClientHandler except) {
        // Save to history (only USER and JOIN/LEAVE messages)
        if (msg.getType() == ChatMessage.Type.USER ||
            msg.getType() == ChatMessage.Type.JOIN ||
            msg.getType() == ChatMessage.Type.LEAVE) {
            synchronized (history) {
                history.add(msg);
                if (history.size() > MAX_HISTORY) {
                    history.remove(0);
                }
            }
        }

        for (ClientHandler client : clients) {
            if (client != except) {
                client.sendMessage(msg);
            }
        }
    }

    /**
     * Returns a snapshot of recent message history.
     */
    public List<ChatMessage> getHistory() {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    // --- Entry point ---

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port, using default: " + DEFAULT_PORT);
            }
        }
        new ChatServer(port).start();
    }
}
