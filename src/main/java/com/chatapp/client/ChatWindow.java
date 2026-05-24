package com.chatapp.client;

import com.chatapp.model.ChatMessage;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * The main chat window.
 * Shows the message list, an input bar, and a sidebar with connected users.
 */
public class ChatWindow {

    private final ServerConnection connection;
    private final String username;

    private final ObservableList<ChatMessage> messages = FXCollections.observableArrayList();
    private final ObservableList<String> onlineUsers = FXCollections.observableArrayList();

    private ListView<ChatMessage> messageList;
    private TextField inputField;
    private Label statusLabel;

    public ChatWindow(String host, int port, String username) throws IOException {
        this.username = username;
        this.connection = new ServerConnection(host, port, username,
                this::onMessageReceived,
                this::onDisconnected);
        connection.connect();
    }

    /**
     * Builds and shows the chat window on the given stage.
     */
    public void show(Stage stage) {
        stage.setTitle("⬡ ChatApp — " + username);
        stage.setMinWidth(700);
        stage.setMinHeight(500);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d0f1a;");

        root.setTop(buildTopBar());
        root.setCenter(buildChatArea());
        root.setRight(buildSidebar());
        root.setBottom(buildInputBar());

        Scene scene = new Scene(root, 860, 580);
        stage.setScene(scene);
        stage.setResizable(true);

        stage.setOnCloseRequest(e -> {
            connection.disconnect();
            Platform.exit();
        });

        stage.show();
        inputField.requestFocus();
    }

    // -------------------------------------------------------------------------
    // UI Components
    // -------------------------------------------------------------------------

    private HBox buildTopBar() {
        Text logo = new Text("⬡ ChatApp");
        logo.setFont(Font.font("Monospaced", FontWeight.BOLD, 18));
        logo.setStyle("-fx-fill: #64FFDA;");

        Text roomLabel = new Text("  /  General");
        roomLabel.setStyle("-fx-fill: #555a6e; -fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusLabel = new Label("● Connected as " + username);
        statusLabel.setStyle("-fx-text-fill: #6BCB77; -fx-font-size: 11px;");

        HBox bar = new HBox(8, logo, roomLabel, spacer, statusLabel);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 20, 14, 20));
        bar.setStyle(
            "-fx-background-color: #161825;" +
            "-fx-border-color: transparent transparent #1e2030 transparent;" +
            "-fx-border-width: 0 0 1 0;"
        );
        return bar;
    }

    private StackPane buildChatArea() {
        messageList = new ListView<>(messages);
        messageList.setCellFactory(lv -> new MessageCell(username));
        messageList.setStyle(
            "-fx-background-color: #0d0f1a;" +
            "-fx-background-insets: 0;" +
            "-fx-padding: 8 0 8 0;"
        );
        messageList.setFocusTraversable(false);

        // Scroll to bottom when new messages arrive
        messages.addListener((javafx.collections.ListChangeListener<ChatMessage>) c -> {
            Platform.runLater(() -> {
                if (!messages.isEmpty()) {
                    messageList.scrollTo(messages.size() - 1);
                }
            });
        });

        StackPane pane = new StackPane(messageList);
        pane.setStyle("-fx-background-color: #0d0f1a;");
        return pane;
    }

    private VBox buildSidebar() {
        Label header = new Label("ONLINE");
        header.setStyle(
            "-fx-text-fill: #555a6e;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 1px;"
        );

        ListView<String> userList = new ListView<>(onlineUsers);
        userList.setPrefWidth(160);
        userList.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background-insets: 0;"
        );
        userList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String user, boolean empty) {
                super.updateItem(user, empty);
                setStyle("-fx-background-color: transparent;");
                if (empty || user == null) {
                    setGraphic(null);
                } else {
                    boolean isSelf = user.equals(username);
                    Label dot = new Label("●");
                    dot.setStyle("-fx-text-fill: #6BCB77; -fx-font-size: 9px;");
                    Label name = new Label(user + (isSelf ? " (you)" : ""));
                    name.setStyle(
                        "-fx-text-fill: " + (isSelf ? "#64FFDA" : "#adb5d0") + ";" +
                        "-fx-font-size: 12px;"
                    );
                    HBox row = new HBox(6, dot, name);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setPadding(new Insets(3, 0, 3, 0));
                    setGraphic(row);
                }
            }
        });
        VBox.setVgrow(userList, Priority.ALWAYS);

        // Start with self in the list
        onlineUsers.add(username);

        VBox sidebar = new VBox(12, header, userList);
        sidebar.setPadding(new Insets(20, 14, 14, 14));
        sidebar.setStyle(
            "-fx-background-color: #111320;" +
            "-fx-border-color: transparent transparent transparent #1e2030;" +
            "-fx-border-width: 0 0 0 1;"
        );
        sidebar.setPrefWidth(175);
        return sidebar;
    }

    private HBox buildInputBar() {
        inputField = new TextField();
        inputField.setPromptText("Type a message…");
        inputField.setStyle(
            "-fx-background-color: #1e2030;" +
            "-fx-text-fill: #e0e4f0;" +
            "-fx-prompt-text-fill: #555a6e;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #2a2d3e;" +
            "-fx-border-radius: 10;" +
            "-fx-padding: 10 14 10 14;" +
            "-fx-font-size: 13px;"
        );
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button sendBtn = new Button("Send ↑");
        sendBtn.setStyle(
            "-fx-background-color: #64FFDA;" +
            "-fx-text-fill: #0d0f1a;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10 18 10 18;"
        );

        Runnable sendAction = () -> {
            String text = inputField.getText().trim();
            if (text.isEmpty() || !connection.isConnected()) return;

            ChatMessage msg = new ChatMessage(ChatMessage.Type.USER, username, text);
            connection.send(msg);

            // Show own message immediately (server doesn't echo back)
            Platform.runLater(() -> {
                messages.add(msg);
                inputField.clear();
            });
        };

        sendBtn.setOnAction(e -> sendAction.run());
        inputField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) sendAction.run();
        });

        HBox bar = new HBox(10, inputField, sendBtn);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(12, 16, 16, 16));
        bar.setStyle(
            "-fx-background-color: #161825;" +
            "-fx-border-color: #1e2030 transparent transparent transparent;" +
            "-fx-border-width: 1 0 0 0;"
        );
        return bar;
    }

    // -------------------------------------------------------------------------
    // Event Handlers
    // -------------------------------------------------------------------------

    private void onMessageReceived(ChatMessage msg) {
        Platform.runLater(() -> {
            messages.add(msg);

            // Update online user list based on JOIN/LEAVE events
            switch (msg.getType()) {
                case JOIN -> {
                    // Extract username from "X has joined the chat."
                    String joiner = msg.getContent().replace(" has joined the chat.", "").trim();
                    if (!onlineUsers.contains(joiner)) {
                        onlineUsers.add(joiner);
                    }
                }
                case LEAVE -> {
                    String leaver = msg.getContent().replace(" has left the chat.", "").trim();
                    onlineUsers.remove(leaver);
                }
                default -> {}
            }
        });
    }

    private void onDisconnected() {
        Platform.runLater(() -> {
            statusLabel.setText("● Disconnected");
            statusLabel.setStyle("-fx-text-fill: #FF6B6B; -fx-font-size: 11px;");

            ChatMessage sysMsg = new ChatMessage(ChatMessage.Type.SERVER, "System",
                    "You have been disconnected from the server.");
            messages.add(sysMsg);

            if (inputField != null) inputField.setDisable(true);
        });
    }
}
