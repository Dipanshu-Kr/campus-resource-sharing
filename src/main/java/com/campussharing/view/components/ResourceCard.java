package com.campussharing.view.components;

import com.campussharing.model.Resource;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Reusable card component for displaying a resource.
 */
public class ResourceCard extends VBox {

    public ResourceCard(Resource resource, boolean showOwnerControls, 
                        EventHandler<ActionEvent> onEditOrAction, String actionBtnText,
                        EventHandler<ActionEvent> onSecondaryAction, String secondaryBtnText) {
        
        this.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                      "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        this.setPadding(new Insets(20));
        this.setSpacing(12);
        this.setPrefWidth(280);
        this.setMaxWidth(350);

        Label titleLabel = new Label(resource.getTitle());
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        titleLabel.setWrapText(true);

        Label categoryLabel = new Label("Category: " + resource.getCategory());
        categoryLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
        categoryLabel.setWrapText(true);

        Label conditionLabel = new Label("Condition: " + resource.getCondition());
        conditionLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
        conditionLabel.setWrapText(true);

        Label availabilityLabel = new Label(resource.isAvailable() ? "● Available" : "● Borrowed");
        availabilityLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + (resource.isAvailable() ? "#27ae60;" : "#e74c3c;"));
        availabilityLabel.setWrapText(true);

        Label descLabel = new Label(resource.getDescription());
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: #34495e; -fx-font-size: 14px;");
        descLabel.setMinHeight(Region.USE_PREF_SIZE);

        Label ownerLabel = new Label("Owner: " + (resource.getOwnerName() != null ? resource.getOwnerName() : "You"));
        ownerLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px; -fx-font-style: italic;");
        ownerLabel.setWrapText(true);

        this.getChildren().addAll(titleLabel, categoryLabel, conditionLabel, availabilityLabel, descLabel, ownerLabel);

        if ((actionBtnText != null && onEditOrAction != null) || (secondaryBtnText != null && onSecondaryAction != null)) {
            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);
            this.getChildren().add(spacer);

            HBox actionsBox = new HBox(10);
            
            if (actionBtnText != null) {
                Button actionBtn = new Button(actionBtnText);
                if ("Borrow Request".equals(actionBtnText) && !resource.isAvailable()) {
                    actionBtn.setDisable(true);
                    actionBtn.setText("Unavailable");
                }
                actionBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-border-radius: 4;");
                actionBtn.setOnAction(onEditOrAction);
                actionsBox.getChildren().add(actionBtn);
            }

            if (secondaryBtnText != null) {
                Button secondaryBtn = new Button(secondaryBtnText);
                secondaryBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-border-radius: 4;");
                secondaryBtn.setOnAction(onSecondaryAction);
                actionsBox.getChildren().add(secondaryBtn);
            }
            
            this.getChildren().add(actionsBox);
        }
    }
}
