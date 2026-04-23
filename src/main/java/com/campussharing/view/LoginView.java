package com.campussharing.view;

import com.campussharing.App;
import com.campussharing.controller.AuthController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.Parent;

/**
 * View for user login.
 */
public class LoginView {

    private BorderPane view;
    private final AuthController authController;

    public LoginView() {
        this.authController = new AuthController();
        createView();
    }

    private void createView() {
        view = new BorderPane();
        view.setStyle("-fx-background-color: #f4f4f4;");

        VBox centerBox = new VBox(25);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50));
        BorderPane.setAlignment(centerBox, Pos.CENTER);

        Label title = new Label("Campus Resource Sharing");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        VBox form = new VBox(15);
        form.setMaxWidth(350);
        form.setAlignment(Pos.CENTER);
        form.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");

        Label subtitle = new Label("Please login to your account");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");
        emailField.setPrefHeight(45);
        emailField.setStyle("-fx-font-size: 14px;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefHeight(45);
        passwordField.setStyle("-fx-font-size: 14px;");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(45);
        loginBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px; -fx-background-radius: 5;");
        
        loginBtn.setOnAction(e -> {
            String error = authController.login(emailField.getText(), passwordField.getText());
            if (error != null) {
                errorLabel.setText(error);
                errorLabel.setVisible(true);
            } else {
                emailField.clear();
                passwordField.clear();
                errorLabel.setVisible(false);
                App.navigate(App.DASHBOARD);
            }
        });

        Hyperlink registerLink = new Hyperlink("New here? Create an account");
        registerLink.setStyle("-fx-font-size: 14px;");
        registerLink.setOnAction(e -> App.navigate(App.REGISTER));

        form.getChildren().addAll(subtitle, emailField, passwordField, errorLabel, loginBtn, registerLink);
        centerBox.getChildren().addAll(title, form);
        
        view.setCenter(centerBox);
    }

    public Parent getView() {
        return view;
    }
}
