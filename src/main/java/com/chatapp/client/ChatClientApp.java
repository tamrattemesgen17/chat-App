package com.chatapp.client;

import com.chatapp.server.ChatServer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Entry point for the JavaFX Chat Client.
 * Shows a login screen then launches the main chat window.
 *
 * Usage: mvn javafx:run
 * Or:    java --module-path <javafx-sdk>/lib --add-modules javafx.controls,javafx.fxml \
 *             -cp target/classes com.chatapp.client.ChatClientApp
 */
public class ChatClientApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Java Chat — Connect");
        primaryStage.setResizable(false);

        Scene loginScene = buildLoginScene(primaryStage);
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    // -------------------------------------------------------------------------
    // Login Screen
    // -------------------------------------------------------------------------

    private Scene buildLoginScene(Stage stage) {
        // Background
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #0d0f1a;");
        root.setPrefSize(420, 340);

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(36));
        card.setMaxWidth(340);
        card.setStyle(
            "-fx-background-color: #161825;" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 24, 0, 0, 4);"
        );

        // Title
        Text title = new Text("⬡ ChatApp");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 28));
        title.setFill(Color.web("#64FFDA"));

        Text subtitle = new Text("Connect to a chat room");
        subtitle.setStyle("-fx-fill: #555a6e; -fx-font-size: 13px;");

        // Fields
        TextField usernameField = styledField("Username");
        TextField hostField     = styledField("Host (default: localhost)");
        TextField portField     = styledField("Port (default: " + ChatServer.DEFAULT_PORT + ")");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #FF6B6B; -fx-font-size: 11px;");
        errorLabel.setWrapText(true);

        // Connect button
        Button connectBtn = new Button("Connect →");
        connectBtn.setMaxWidth(Double.MAX_VALUE);
        connectBtn.setStyle(
            "-fx-background-color: #64FFDA;" +
            "-fx-text-fill: #0d0f1a;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10 0 10 0;"
        );
        connectBtn.setOnMouseEntered(e -> connectBtn.setStyle(
            "-fx-background-color: #38D9A9;" +
            "-fx-text-fill: #0d0f1a;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10 0 10 0;"
        ));
        connectBtn.setOnMouseExited(e -> connectBtn.setStyle(
            "-fx-background-color: #64FFDA;" +
            "-fx-text-fill: #0d0f1a;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10 0 10 0;"
        ));

        connectBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String host     = hostField.getText().trim();
            String portStr  = portField.getText().trim();

            if (username.isEmpty()) {
                errorLabel.setText("Username cannot be empty.");
                return;
            }
            if (username.length() > 20) {
                errorLabel.setText("Username max 20 characters.");
                return;
            }

            String resolvedHost = host.isEmpty() ? "localhost" : host;
            int resolvedPort = ChatServer.DEFAULT_PORT;
            if (!portStr.isEmpty()) {
                try {
                    resolvedPort = Integer.parseInt(portStr);
                } catch (NumberFormatException ex) {
                    errorLabel.setText("Invalid port number.");
                    return;
                }
            }

            errorLabel.setText("Connecting...");
            connectBtn.setDisable(true);

            final String finalHost = resolvedHost;
            final int finalPort = resolvedPort;
            final String finalUser = username;

            new Thread(() -> {
                try {
                    ChatWindow chatWindow = new ChatWindow(finalHost, finalPort, finalUser);
                    Platform.runLater(() -> {
                        chatWindow.show(stage);
                    });
                } catch (IOException ex) {
                    Platform.runLater(() -> {
                        errorLabel.setText("Could not connect: " + ex.getMessage());
                        connectBtn.setDisable(false);
                    });
                }
            }, "connect-thread").start();
        });

        // Allow Enter key to trigger connect
        portField.setOnAction(e -> connectBtn.fire());
        usernameField.setOnAction(e -> connectBtn.fire());

        card.getChildren().addAll(title, subtitle, usernameField, hostField, portField, errorLabel, connectBtn);
        root.getChildren().add(card);

        return new Scene(root, 420, 340);
    }

    private TextField styledField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(
            "-fx-background-color: #1e2030;" +
            "-fx-text-fill: #e0e4f0;" +
            "-fx-prompt-text-fill: #555a6e;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #2a2d3e;" +
            "-fx-border-radius: 8;" +
            "-fx-padding: 8 12 8 12;" +
            "-fx-font-size: 13px;"
        );
        return field;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
