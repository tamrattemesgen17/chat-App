package com.chatapp.client;

import com.chatapp.model.ChatMessage;
import com.chatapp.util.ColorUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Custom ListCell that renders each ChatMessage with sender color,
 * timestamp, and appropriate styling per message type.
 */
public class MessageCell extends ListCell<ChatMessage> {

    private final String selfUsername;

    public MessageCell(String selfUsername) {
        this.selfUsername = selfUsername;
    }

    @Override
    protected void updateItem(ChatMessage msg, boolean empty) {
        super.updateItem(msg, empty);
        setStyle("-fx-background-color: transparent;");
        setPadding(new Insets(2, 8, 2, 8));

        if (empty || msg == null) {
            setGraphic(null);
            return;
        }

        switch (msg.getType()) {
            case JOIN, LEAVE, SERVER -> setGraphic(buildSystemMessage(msg));
            case USER, HISTORY -> setGraphic(buildUserMessage(msg));
        }
    }

    private HBox buildUserMessage(ChatMessage msg) {
        boolean isSelf = msg.getSender().equals(selfUsername);

        // Sender label
        Label senderLabel = new Label(msg.getSender());
        String color = ColorUtil.cssColorFor(msg.getSender());
        senderLabel.setStyle(
            "-fx-text-fill: " + color + ";" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;"
        );

        // Timestamp label
        Label timeLabel = new Label(msg.getTimestamp());
        timeLabel.setStyle("-fx-text-fill: #555a6e; -fx-font-size: 10px;");

        // Header row: sender + time
        HBox header = new HBox(6, senderLabel, timeLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        // Message content
        Text contentText = new Text(msg.getContent());
        contentText.setStyle("-fx-fill: #e0e4f0; -fx-font-size: 13px;");
        TextFlow contentFlow = new TextFlow(contentText);
        contentFlow.setMaxWidth(420);

        // Bubble
        VBox bubble = new VBox(3, header, contentFlow);
        bubble.setPadding(new Insets(7, 12, 7, 12));
        bubble.setMaxWidth(440);

        if (isSelf) {
            bubble.setStyle(
                "-fx-background-color: #1e3a5f;" +
                "-fx-background-radius: 14 14 4 14;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 1);"
            );
        } else {
            bubble.setStyle(
                "-fx-background-color: #252836;" +
                "-fx-background-radius: 14 14 14 4;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 1);"
            );
        }

        HBox row = new HBox(bubble);
        row.setPadding(new Insets(2, 0, 2, 0));
        row.setAlignment(isSelf ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        return row;
    }

    private HBox buildSystemMessage(ChatMessage msg) {
        String icon = switch (msg.getType()) {
            case JOIN -> "⟶";
            case LEAVE -> "⟵";
            default -> "◆";
        };

        Label label = new Label(icon + "  " + msg.getContent() + "  [" + msg.getTimestamp() + "]");
        label.setStyle(
            "-fx-text-fill: #555a6e;" +
            "-fx-font-size: 11px;" +
            "-fx-font-style: italic;"
        );

        HBox row = new HBox(label);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(4, 0, 4, 0));
        return row;
    }
}
