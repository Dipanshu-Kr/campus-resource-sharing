package com.campussharing.view;

import com.campussharing.App;
import com.campussharing.controller.AuthController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/**
 * View for user registration.
 */
public class RegisterView {

    private BorderPane view;
    private final AuthController authController;

    public RegisterView() {
        this.authController = new AuthController();
        createView();
    }

    private void createView() {
        view = new BorderPane();
        view.setStyle("-fx-background-color: #f4f4f4;");

        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(30));

        Label title = new Label("Join Campus Sharing");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        title.setWrapText(true);

        VBox form = new VBox(12);
        form.setMaxWidth(400);
        form.setPadding(new Insets(30));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");

        Label subtitle = new Label("Create your account to start borrowing");
        subtitle.setStyle("-fx-font-size: 15px; -fx-text-fill: #7f8c8d;");
        subtitle.setPadding(new Insets(0, 0, 10, 0));

        TextField nameField = createStyledTextField("Full Name");
        TextField emailField = createStyledTextField("Email Address");
        TextField studentIdField = createStyledTextField("Student ID");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(40);
        
        TextField phoneField = createStyledTextField("Phone Number (Required)");
        TextField whatsappField = createStyledTextField("WhatsApp Number (Optional)");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);

        Label successLabel = new Label();
        successLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        successLabel.setWrapText(true);
        successLabel.setVisible(false);

        Button registerBtn = new Button("Create Account");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setPrefHeight(45);
        registerBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px; -fx-background-radius: 5;");

        registerBtn.setOnAction(e -> {
            String error = authController.register(
                nameField.getText(), emailField.getText(), passwordField.getText(),
                studentIdField.getText(), phoneField.getText(), whatsappField.getText()
            );

            if (error != null) {
                errorLabel.setText(error);
                errorLabel.setVisible(true);
                successLabel.setVisible(false);
            } else {
                errorLabel.setVisible(false);
                successLabel.setText("Registration successful! Redirecting to login...");
                successLabel.setVisible(true);
                // Simple delay simulation before navigation could be here, but for now just clear
                clearFields(nameField, emailField, studentIdField, passwordField, phoneField, whatsappField);
            }
        });

        Hyperlink loginLink = new Hyperlink("Already have an account? Login here");
        loginLink.setOnAction(e -> App.navigate(App.LOGIN));

        form.getChildren().addAll(subtitle, nameField, emailField, studentIdField, passwordField, phoneField, whatsappField, errorLabel, successLabel, registerBtn, loginLink);
        
        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxWidth(450);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        
        centerBox.getChildren().addAll(title, scrollPane);
        view.setCenter(centerBox);
    }

    private TextField createStyledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(40);
        tf.setStyle("-fx-font-size: 14px;");
        return tf;
    }

    private void clearFields(TextField n, TextField e, TextField s, PasswordField p, TextField ph, TextField w) {
        n.clear(); e.clear(); s.clear(); p.clear(); ph.clear(); w.clear();
    }

    public Parent getView() {
        return view;
    }
}
