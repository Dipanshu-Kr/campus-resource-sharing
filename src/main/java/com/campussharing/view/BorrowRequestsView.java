package com.campussharing.view;

import com.campussharing.App;
import com.campussharing.SessionManager;
import com.campussharing.controller.BorrowController;
import com.campussharing.model.BorrowRequest;
import com.campussharing.view.components.NavBar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * View for owners to manage incoming borrow requests.
 */
public class BorrowRequestsView {

    private BorderPane view;
    private final BorrowController borrowController;

    public BorrowRequestsView() {
        this.borrowController = new BorrowController();
        createView();
    }

    private void createView() {
        view = new BorderPane();
        view.setStyle("-fx-background-color: #f4f4f4;");

        NavBar navBar = new NavBar(App.BORROW_REQUESTS);
        view.setTop(navBar);

        VBox content = new VBox(25);
        content.setPadding(new Insets(30));
        VBox.setVgrow(content, Priority.ALWAYS);

        Label headerLabel = new Label("Incoming Borrow Requests");
        headerLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        headerLabel.setWrapText(true);

        VBox requestsList = new VBox(15);
        requestsList.setPadding(new Insets(10, 0, 10, 0));

        int ownerId = SessionManager.getInstance().getCurrentUser().getId();
        List<BorrowRequest> incomingRequests = borrowController.getIncomingRequests(ownerId);

        if (incomingRequests.isEmpty()) {
            Label placeholder = new Label("You have no pending incoming requests. Check back later!");
            placeholder.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic; -fx-font-size: 16px;");
            placeholder.setWrapText(true);
            requestsList.getChildren().add(placeholder);
        } else {
            for (BorrowRequest req : incomingRequests) {
                HBox reqRow = new HBox(20);
                reqRow.setPadding(new Insets(20));
                reqRow.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 8, 0, 0, 4);");
                reqRow.setAlignment(Pos.CENTER_LEFT);

                VBox detailsBox = new VBox(8);
                Label resourceLabel = new Label("Resource: " + req.getResourceTitle());
                resourceLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #2c3e50;");
                resourceLabel.setWrapText(true);
                
                Label borrowerLabel = new Label("Borrower: " + req.getBorrowerName());
                borrowerLabel.setStyle("-fx-font-size: 15px; -fx-text-fill: #34495e;");
                
                Label emailLabel = new Label("Email: " + req.getBorrowerEmail());
                emailLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
                
                Label dateLabel = new Label("Requested on: " + req.getRequestDate());
                dateLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 13px; -fx-font-style: italic;");
                
                detailsBox.getChildren().addAll(resourceLabel, borrowerLabel, emailLabel, dateLabel);
                HBox.setHgrow(detailsBox, Priority.ALWAYS);

                Button acceptBtn = new Button("Accept");
                acceptBtn.setPrefWidth(100);
                acceptBtn.setPrefHeight(40);
                acceptBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
                acceptBtn.setOnAction(e -> {
                    String error = borrowController.acceptRequest(req.getId(), req.getResourceId());
                    handleResult(error);
                });

                Button rejectBtn = new Button("Reject");
                rejectBtn.setPrefWidth(100);
                rejectBtn.setPrefHeight(40);
                rejectBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
                rejectBtn.setOnAction(e -> {
                    String error = borrowController.rejectRequest(req.getId());
                    handleResult(error);
                });

                reqRow.getChildren().addAll(detailsBox, acceptBtn, rejectBtn);
                requestsList.getChildren().add(reqRow);
            }
        }

        ScrollPane scrollPane = new ScrollPane(requestsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        content.getChildren().addAll(headerLabel, scrollPane);
        view.setCenter(content);
    }
    
    private void handleResult(String error) {
        if (error != null) {
            Alert alert = new Alert(Alert.AlertType.ERROR, error);
            alert.showAndWait();
        } else {
            App.navigate(App.BORROW_REQUESTS); // Refresh view
        }
    }

    public Parent getView() {
        return view;
    }
}
