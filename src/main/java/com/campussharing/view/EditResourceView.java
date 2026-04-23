package com.campussharing.view;

import com.campussharing.App;
import com.campussharing.SessionManager;
import com.campussharing.controller.ResourceController;
import com.campussharing.model.Resource;
import com.campussharing.view.components.NavBar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * View for editing or deleting an existing resource.
 */
public class EditResourceView {

    public static Resource resourceToEdit; // Set before navigating

    private VBox view;
    private final ResourceController resourceController;

    public EditResourceView() {
        this.resourceController = new ResourceController();
        createView();
    }

    private void createView() {
        view = new VBox();
        view.setStyle("-fx-background-color: #f4f4f4;");

        NavBar navBar = new NavBar(App.DASHBOARD); // Treating this as part of Dashboard flow

        if (resourceToEdit == null) {
            view.getChildren().addAll(navBar, new Label("No resource selected."));
            return;
        }

        VBox formContainer = new VBox(20);
        formContainer.setPadding(new Insets(40));
        formContainer.setAlignment(Pos.CENTER);

        VBox form = new VBox(15);
        form.setMaxWidth(400);
        form.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label titleLabel = new Label("Edit Resource");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");

        TextField titleField = new TextField(resourceToEdit.getTitle());
        titleField.setStyle("-fx-padding: 10;");

        TextArea descArea = new TextArea(resourceToEdit.getDescription() != null ? resourceToEdit.getDescription() : "");
        descArea.setPrefRowCount(3);
        descArea.setStyle("-fx-padding: 5;");

        ComboBox<String> categoryCombo = new ComboBox<>();
        for (Resource.Category cat : Resource.Category.values()) {
            categoryCombo.getItems().add(cat.name());
        }
        categoryCombo.setValue(resourceToEdit.getCategory());
        categoryCombo.setMaxWidth(Double.MAX_VALUE);
        categoryCombo.setStyle("-fx-padding: 5;");

        ComboBox<String> conditionCombo = new ComboBox<>();
        for (Resource.Condition cond : Resource.Condition.values()) {
            conditionCombo.getItems().add(cond.name());
        }
        conditionCombo.setValue(resourceToEdit.getCondition());
        conditionCombo.setMaxWidth(Double.MAX_VALUE);
        conditionCombo.setStyle("-fx-padding: 5;");

        CheckBox availabilityCheck = new CheckBox("Available for borrowing");
        availabilityCheck.setSelected(resourceToEdit.isAvailable());

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setVisible(false);

        HBox buttonBox = new HBox(10);
        
        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        saveBtn.setOnAction(e -> {
            String error = resourceController.updateResource(
                resourceToEdit.getId(),
                titleField.getText(),
                descArea.getText(),
                categoryCombo.getValue(),
                conditionCombo.getValue(),
                availabilityCheck.isSelected(),
                SessionManager.getInstance().getCurrentUser().getId()
            );

            if (error != null) {
                errorLabel.setText(error);
                errorLabel.setVisible(true);
            } else {
                App.navigate(App.DASHBOARD);
            }
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        deleteBtn.setOnAction(e -> {
            resourceController.deleteResource(resourceToEdit.getId(), SessionManager.getInstance().getCurrentUser().getId());
            App.navigate(App.DASHBOARD);
        });

        buttonBox.getChildren().addAll(saveBtn, deleteBtn);
        buttonBox.setAlignment(Pos.CENTER);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #007bff;");
        cancelBtn.setOnAction(e -> App.navigate(App.DASHBOARD));

        form.getChildren().addAll(titleLabel, titleField, descArea, categoryCombo, conditionCombo, availabilityCheck, errorLabel, buttonBox, cancelBtn);
        form.setAlignment(Pos.CENTER);
        
        formContainer.getChildren().add(form);

        view.getChildren().addAll(navBar, formContainer);
    }

    public Parent getView() {
        return view;
    }
}
