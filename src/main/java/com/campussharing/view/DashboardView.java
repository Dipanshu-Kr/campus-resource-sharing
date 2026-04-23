package com.campussharing.view;

import com.campussharing.App;
import com.campussharing.SessionManager;
import com.campussharing.controller.BorrowController;
import com.campussharing.controller.ResourceController;
import com.campussharing.model.BorrowRequest;
import com.campussharing.model.Resource;
import com.campussharing.model.User;
import com.campussharing.view.components.NavBar;
import com.campussharing.view.components.ResourceCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * Dashboard View for showing user's listed items, borrowed items, and statistics.
 */
public class DashboardView {

    private BorderPane view;
    private final ResourceController resourceController;
    private final BorrowController borrowController;
    private final User currentUser;

    public DashboardView() {
        this.resourceController = new ResourceController();
        this.borrowController = new BorrowController();
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        createView();
    }

    private void createView() {
        view = new BorderPane();
        view.setStyle("-fx-background-color: #f4f4f4;");

        NavBar navBar = new NavBar(App.DASHBOARD);
        view.setTop(navBar);

        VBox content = new VBox(25);
        content.setPadding(new Insets(30));
        VBox.setVgrow(content, Priority.ALWAYS);

        // Header and Add Button
        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Label welcomeLabel = new Label("Dashboard Overview");
        welcomeLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        welcomeLabel.setWrapText(true);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button addResourceBtn = new Button("+ List New Resource");
        addResourceBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5;");
        addResourceBtn.setOnAction(e -> App.navigate(App.ADD_RESOURCE));
        
        headerBox.getChildren().addAll(welcomeLabel, spacer, addResourceBtn);

        // Sections Box
        VBox sectionsBox = new VBox(40);
        sectionsBox.setPadding(new Insets(10, 0, 10, 0));

        // Section: My Listed Resources
        VBox myResourcesSection = createSectionTitle("My Shared Resources");
        FlowPane myResourcesPane = new FlowPane(20, 20);
        myResourcesPane.setPadding(new Insets(5));
        List<Resource> myResources = resourceController.getMyResources(currentUser.getId());
        
        if (myResources.isEmpty()) {
            Label placeholder = new Label("You haven't shared any resources yet. Start sharing to help others!");
            placeholder.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");
            placeholder.setWrapText(true);
            myResourcesPane.getChildren().add(placeholder);
        } else {
            for (Resource r : myResources) {
                ResourceCard card = new ResourceCard(r, true, e -> {
                    EditResourceView.resourceToEdit = r;
                    App.navigate(App.EDIT_RESOURCE);
                }, "Edit Item", null, null);
                myResourcesPane.getChildren().add(card);
            }
        }
        myResourcesSection.getChildren().add(myResourcesPane);

        // Section: My Borrow Status
        VBox myRequestsSection = createSectionTitle("Borrow Requests & Status");
        VBox requestsList = new VBox(12);
        List<BorrowRequest> myRequests = borrowController.getMyRequests(currentUser.getId());
        
        if (myRequests.isEmpty()) {
            Label placeholder = new Label("No active borrow requests or borrowed items.");
            placeholder.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");
            placeholder.setWrapText(true);
            requestsList.getChildren().add(placeholder);
        } else {
            for (BorrowRequest req : myRequests) {
                HBox reqRow = new HBox(20);
                reqRow.setPadding(new Insets(15));
                reqRow.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");
                reqRow.setAlignment(Pos.CENTER_LEFT);

                Label title = new Label(req.getResourceTitle());
                title.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
                title.setWrapText(true);
                HBox.setHgrow(title, Priority.SOMETIMES);
                title.setMinWidth(200);

                Label owner = new Label("Owner: " + req.getOwnerName());
                owner.setStyle("-fx-text-fill: #7f8c8d;");
                owner.setMinWidth(150);
                
                Label status = new Label("Status: " + req.getStatus());
                status.setMinWidth(120);
                if ("PENDING".equals(req.getStatus())) status.setTextFill(Color.DARKORANGE);
                else if ("APPROVED".equals(req.getStatus())) status.setTextFill(Color.DARKGREEN);
                else if ("REJECTED".equals(req.getStatus())) status.setTextFill(Color.DARKRED);
                else status.setTextFill(Color.GRAY);
                status.setStyle("-fx-font-weight: bold;");

                Region midSpacer = new Region();
                HBox.setHgrow(midSpacer, Priority.ALWAYS);

                reqRow.getChildren().addAll(title, owner, status, midSpacer);
                
                if ("APPROVED".equals(req.getStatus())) {
                    Button returnBtn = new Button("Mark as Returned");
                    returnBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 8 15; -fx-background-radius: 4;");
                    returnBtn.setOnAction(e -> {
                        borrowController.returnResource(req.getId(), req.getResourceId());
                        App.navigate(App.DASHBOARD);
                    });
                    reqRow.getChildren().add(returnBtn);
                }

                requestsList.getChildren().add(reqRow);
            }
        }
        myRequestsSection.getChildren().add(requestsList);

        sectionsBox.getChildren().addAll(myResourcesSection, myRequestsSection);
        
        ScrollPane scrollPane = new ScrollPane(sectionsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setPadding(new Insets(10, 0, 10, 0));
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        content.getChildren().addAll(headerBox, scrollPane);
        view.setCenter(content);
    }

    private VBox createSectionTitle(String title) {
        VBox box = new VBox(12);
        Label label = new Label(title);
        label.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #34495e;");
        Separator separator = new Separator();
        box.getChildren().addAll(label, separator);
        return box;
    }

    public Parent getView() {
        return view;
    }
}
