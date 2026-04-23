package com.campussharing.view;

import com.campussharing.App;
import com.campussharing.SessionManager;
import com.campussharing.controller.BorrowController;
import com.campussharing.controller.ResourceController;
import com.campussharing.model.Resource;
import com.campussharing.view.components.NavBar;
import com.campussharing.view.components.ResourceCard;
import com.campussharing.dao.UserDAO;
import com.campussharing.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Optional;

/**
 * View for browsing, searching and requesting other resources.
 */
public class BrowseResourcesView {

    private BorderPane view;
    private final ResourceController resourceController;
    private final BorrowController borrowController;

    private FlowPane resultsPane;
    private TextField searchField;
    private ComboBox<String> categoryCombo;

    public BrowseResourcesView() {
        this.resourceController = new ResourceController();
        this.borrowController = new BorrowController();
        createView();
    }

    private void createView() {
        view = new BorderPane();
        view.setStyle("-fx-background-color: #f4f4f4;");

        NavBar navBar = new NavBar(App.BROWSE);
        view.setTop(navBar);

        VBox content = new VBox(25);
        content.setPadding(new Insets(30));
        VBox.setVgrow(content, Priority.ALWAYS);

        // Header
        Label headerLabel = new Label("Explore Available Resources");
        headerLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        headerLabel.setWrapText(true);

        // Search Bar
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(10, 0, 10, 0));
        
        searchField = new TextField();
        searchField.setPromptText("Search item names or descriptions...");
        searchField.setPrefWidth(350);
        searchField.setPrefHeight(40);
        searchField.setStyle("-fx-font-size: 14px;");
        
        categoryCombo = new ComboBox<>();
        categoryCombo.getItems().add("ALL CATEGORIES");
        for (Resource.Category cat : Resource.Category.values()) {
            categoryCombo.getItems().add(cat.name());
        }
        categoryCombo.getSelectionModel().selectFirst();
        categoryCombo.setPrefHeight(40);
        categoryCombo.setStyle("-fx-font-size: 14px;");

        Button searchBtn = new Button("Search / Filter");
        searchBtn.setPrefHeight(40);
        searchBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 0 20; -fx-background-radius: 5;");
        searchBtn.setOnAction(e -> doSearch());

        searchBox.getChildren().addAll(searchField, categoryCombo, searchBtn);

        // Results Grid
        resultsPane = new FlowPane(20, 20);
        resultsPane.setPadding(new Insets(10, 0, 10, 0));
        
        ScrollPane scrollPane = new ScrollPane(resultsPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        // Initial load
        doSearch();

        content.getChildren().addAll(headerLabel, searchBox, scrollPane);
        view.setCenter(content);
    }

    private void doSearch() {
        resultsPane.getChildren().clear();
        String query = searchField.getText();
        String category = categoryCombo.getValue();
        if ("ALL CATEGORIES".equals(category)) category = "ALL";

        List<Resource> resources = resourceController.searchResources(query, category);
        int currentUserId = SessionManager.getInstance().getCurrentUser().getId();

        if (resources.isEmpty()) {
            Label placeholder = new Label("No resources found matching your criteria.");
            placeholder.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic; -fx-font-size: 16px;");
            resultsPane.getChildren().add(placeholder);
        } else {
            for (Resource r : resources) {
                if (r.getOwnerId() == currentUserId) continue;

                ResourceCard card = new ResourceCard(r, false, 
                    e -> handleBorrowRequest(r), "Request Borrow",
                    e -> handleContactOwner(r), "Contact Owner");
                resultsPane.getChildren().add(card);
            }
        }
    }

    private void handleBorrowRequest(Resource r) {
        int borrowerId = SessionManager.getInstance().getCurrentUser().getId();
        String error = borrowController.requestBorrow(r.getId(), borrowerId);

        Alert alert = new Alert(error == null ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setTitle(error == null ? "Success" : "Error");
        if (error == null) {
            alert.setContentText("Your borrow request has been sent to " + r.getOwnerName() + ".");
        } else {
            alert.setContentText(error);
        }
        alert.showAndWait();
    }

    private void handleContactOwner(Resource r) {
        UserDAO userDAO = new UserDAO();
        Optional<User> ownerOpt = userDAO.findById(r.getOwnerId());
        
        if (ownerOpt.isPresent()) {
            User owner = ownerOpt.get();
            
            Alert alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Contact Information");
            alert.setHeaderText("Owner: " + owner.getName());
            
            VBox contentBox = new VBox(15);
            contentBox.setPadding(new Insets(10));
            contentBox.getChildren().addAll(
                new Label("📧 Email: " + owner.getEmail()),
                new Label("📱 Phone: " + (owner.getPhoneNumber() != null ? owner.getPhoneNumber() : "N/A")),
                new Label("💬 WhatsApp: " + (owner.getWhatsappNumber() != null ? owner.getWhatsappNumber() : "N/A"))
            );
            
            ButtonType messageType = new ButtonType("Send In-App Message", ButtonBar.ButtonData.OK_DONE);
            ButtonType closeType = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(messageType, closeType);
            
            alert.getDialogPane().setContent(contentBox);
            alert.getDialogPane().setMinWidth(350);
            
            alert.showAndWait().ifPresent(type -> {
                if (type == messageType) {
                    ChatView.recipient = owner;
                    App.navigate(App.CHAT);
                }
            });
        } else {
            new Alert(Alert.AlertType.ERROR, "Could not retrieve owner contact details.").showAndWait();
        }
    }

    public Parent getView() {
        return view;
    }
}
