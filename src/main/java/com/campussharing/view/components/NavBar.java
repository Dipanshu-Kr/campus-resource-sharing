package com.campussharing.view.components;

import com.campussharing.App;
import com.campussharing.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Reusable Navigation bar for all authenticated views.
 */
public class NavBar extends HBox {

    public NavBar(String currentView) {
        this.setPadding(new Insets(15, 20, 15, 20));
        this.setSpacing(15);
        this.setAlignment(Pos.CENTER_LEFT);
        this.setStyle("-fx-background-color: #2b2b2b;");

        Label title = new Label("Campus Resource Sharing");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnDashboard = createNavButton("Dashboard", currentView.equals(App.DASHBOARD));
        btnDashboard.setOnAction(e -> App.navigate(App.DASHBOARD));

        Button btnBrowse = createNavButton("Browse Resources", currentView.equals(App.BROWSE));
        btnBrowse.setOnAction(e -> App.navigate(App.BROWSE));

        Button btnRequests = createNavButton("Borrow Requests", currentView.equals(App.BORROW_REQUESTS));
        btnRequests.setOnAction(e -> App.navigate(App.BORROW_REQUESTS));

        Button btnMessages = createNavButton("Messages", currentView.equals("MESSAGES") || currentView.equals(App.INBOX) || currentView.equals(App.CHAT));
        btnMessages.setOnAction(e -> App.navigate(App.INBOX));

        String userName = SessionManager.getInstance().getCurrentUser().getName();
        Label userLabel = new Label("Hi, " + userName);
        userLabel.setStyle("-fx-text-fill: lightgray; -fx-font-size: 14px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; " +
                           "-fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 4;");
        btnLogout.setOnAction(e -> App.logout());

        this.getChildren().addAll(title, spacer, btnDashboard, btnBrowse, btnRequests, btnMessages, userLabel, btnLogout);
    }

    private Button createNavButton(String text, boolean isActive) {
        Button btn = new Button(text);
        if (isActive) {
            btn.setStyle("-fx-background-color: #4a4a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 4;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 8 15;");
        }
        return btn;
    }
}
