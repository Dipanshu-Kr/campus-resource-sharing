package com.campussharing.view;

import com.campussharing.SessionManager;
import com.campussharing.controller.MessageController;
import com.campussharing.model.Message;
import com.campussharing.model.User;
import com.campussharing.view.components.NavBar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Modern chat interface for in-app messaging.
 */
public class ChatView {

    public static User recipient; // Set before navigating

    private VBox view;
    private final MessageController messageController;
    private VBox messageDisplayArea;
    private ScrollPane scrollPane;

    public ChatView() {
        this.messageController = new MessageController();
        createView();
    }

    private void createView() {
        view = new VBox();
        view.setStyle("-fx-background-color: #f4f4f4;");

        NavBar navBar = new NavBar("MESSAGES");

        if (recipient == null) {
            view.getChildren().addAll(navBar, new Label("Please select a conversation."));
            return;
        }

        VBox chatContainer = new VBox();
        VBox.setVgrow(chatContainer, Priority.ALWAYS);
        chatContainer.setPadding(new Insets(20));

        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 15, 0));
        Label recipientName = new Label("Chat with " + recipient.getName());
        recipientName.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        header.getChildren().add(recipientName);

        // Messages Area
        scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        scrollPane.setStyle("-fx-background-color: white; -fx-background-radius: 8;");

        messageDisplayArea = new VBox(10);
        messageDisplayArea.setPadding(new Insets(15));
        scrollPane.setContent(messageDisplayArea);

        // Input Area
        HBox inputArea = new HBox(10);
        inputArea.setPadding(new Insets(15, 0, 0, 0));
        TextField messageInput = new TextField();
        messageInput.setPromptText("Type a message...");
        HBox.setHgrow(messageInput, Priority.ALWAYS);
        messageInput.setStyle("-fx-padding: 10;");

        Button sendBtn = new Button("Send");
        sendBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        sendBtn.setOnAction(e -> {
            String content = messageInput.getText();
            if (!content.trim().isEmpty()) {
                messageController.sendMessage(SessionManager.getInstance().getCurrentUser().getId(), recipient.getId(), content);
                messageInput.clear();
                refreshMessages();
            }
        });
        messageInput.setOnAction(sendBtn.getOnAction()); // Send on Enter

        inputArea.getChildren().addAll(messageInput, sendBtn);

        chatContainer.getChildren().addAll(header, scrollPane, inputArea);
        view.getChildren().addAll(navBar, chatContainer);

        refreshMessages();
    }

    private void refreshMessages() {
        messageDisplayArea.getChildren().clear();
        int currentUserId = SessionManager.getInstance().getCurrentUser().getId();
        List<Message> history = messageController.getChatHistory(currentUserId, recipient.getId());

        for (Message m : history) {
            boolean isMine = m.getSenderId() == currentUserId;
            
            HBox msgRow = new HBox();
            msgRow.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

            Label bubble = new Label(m.getContent());
            bubble.setWrapText(true);
            bubble.setMaxWidth(400);
            bubble.setPadding(new Insets(10, 15, 10, 15));
            
            if (isMine) {
                bubble.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-background-radius: 15 15 2 15;");
            } else {
                bubble.setStyle("-fx-background-color: #e9ecef; -fx-text-fill: black; -fx-background-radius: 15 15 15 2;");
            }

            msgRow.getChildren().add(bubble);
            messageDisplayArea.getChildren().add(msgRow);
        }
        
        // Scroll to bottom
        scrollPane.setVvalue(1.0);
    }

    public Parent getView() {
        return view;
    }
}
