package com.campussharing.view;

import com.campussharing.App;
import com.campussharing.SessionManager;
import com.campussharing.controller.MessageController;
import com.campussharing.model.User;
import com.campussharing.view.components.NavBar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * View showing all active conversations for the current user.
 */
public class InboxView {

    private VBox view;
    private final MessageController messageController;

    public InboxView() {
        this.messageController = new MessageController();
        createView();
    }

    private void createView() {
        view = new VBox();
        view.setStyle("-fx-background-color: #f4f4f4;");

        NavBar navBar = new NavBar("MESSAGES");

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label headerLabel = new Label("My Conversations");
        headerLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        VBox conversationsList = new VBox(10);
        int currentUserId = SessionManager.getInstance().getCurrentUser().getId();
        List<User> participants = messageController.getMyConversations(currentUserId);

        if (participants.isEmpty()) {
            conversationsList.getChildren().add(new Label("You have no active messages yet. Contact an owner to start chatting!"));
        } else {
            for (User u : participants) {
                HBox row = new HBox(15);
                row.setPadding(new Insets(15));
                row.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #ddd; -fx-border-radius: 8;");
                row.setAlignment(Pos.CENTER_LEFT);

                Label name = new Label(u.getName());
                name.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Button chatBtn = new Button("Open Chat");
                chatBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
                chatBtn.setOnAction(e -> {
                    ChatView.recipient = u;
                    App.navigate(App.CHAT);
                });

                row.getChildren().addAll(name, spacer, chatBtn);
                conversationsList.getChildren().add(row);
            }
        }

        content.getChildren().addAll(headerLabel, conversationsList);
        view.getChildren().addAll(navBar, content);
    }

    public Parent getView() {
        return view;
    }
}
