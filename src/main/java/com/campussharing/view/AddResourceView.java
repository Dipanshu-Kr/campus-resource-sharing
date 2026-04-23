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
import javafx.scene.layout.VBox;

/**
 * View for adding a new resource.
 */
public class AddResourceView {

    private VBox view;
    private final ResourceController resourceController;

    public AddResourceView() {
        this.resourceController = new ResourceController();
        createView();
    }

    private void createView() {
        view = new VBox();
        view.setStyle("-fx-background-color: #f4f4f4;");

        NavBar navBar = new NavBar(App.ADD_RESOURCE);

        VBox formContainer = new VBox(20);
        formContainer.setPadding(new Insets(40));
        formContainer.setAlignment(Pos.CENTER);

        VBox form = new VBox(15);
        form.setMaxWidth(400);
        form.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label titleLabel = new Label("Add New Resource");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");

        TextField titleField = new TextField();
        titleField.setPromptText("Resource Title (e.g. Calculus Textbook, Scientific Calculator)");
        titleField.setStyle("-fx-padding: 10;");

        TextArea descArea = new TextArea();
        descArea.setPromptText("Description (Optional)");
        descArea.setPrefRowCount(3);
        descArea.setStyle("-fx-padding: 5;");

        ComboBox<String> categoryCombo = new ComboBox<>();
        for (Resource.Category cat : Resource.Category.values()) {
            categoryCombo.getItems().add(cat.name());
        }
        categoryCombo.setPromptText("Select Category");
        categoryCombo.setMaxWidth(Double.MAX_VALUE);
        categoryCombo.setStyle("-fx-padding: 5;");

        ComboBox<String> conditionCombo = new ComboBox<>();
        for (Resource.Condition cond : Resource.Condition.values()) {
            conditionCombo.getItems().add(cond.name());
        }
        conditionCombo.setPromptText("Select Condition");
        conditionCombo.setMaxWidth(Double.MAX_VALUE);
        conditionCombo.setStyle("-fx-padding: 5;");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setVisible(false);

        Button submitBtn = new Button("Add Resource");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        submitBtn.setOnAction(e -> {
            String error = resourceController.addResource(
                titleField.getText(),
                descArea.getText(),
                categoryCombo.getValue(),
                conditionCombo.getValue(),
                SessionManager.getInstance().getCurrentUser().getId()
            );

            if (error != null) {
                errorLabel.setText(error);
                errorLabel.setVisible(true);
            } else {
                App.navigate(App.DASHBOARD);
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setMaxWidth(Double.MAX_VALUE);
        cancelBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #007bff;");
        cancelBtn.setOnAction(e -> App.navigate(App.DASHBOARD));

        form.getChildren().addAll(titleLabel, titleField, descArea, categoryCombo, conditionCombo, errorLabel, submitBtn, cancelBtn);
        formContainer.getChildren().add(form);

        view.getChildren().addAll(navBar, formContainer);
    }

    public Parent getView() {
        return view;
    }
}
