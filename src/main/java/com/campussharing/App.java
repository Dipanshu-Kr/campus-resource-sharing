package com.campussharing;

import com.campussharing.view.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX Application class.
 * Handles the primary stage and routing between different views.
 */
public class App extends Application {

    private static Stage primaryStage;
    private static Scene mainScene;

    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String DASHBOARD = "DASHBOARD";
    public static final String BROWSE = "BROWSE";
    public static final String ADD_RESOURCE = "ADD_RESOURCE";
    public static final String EDIT_RESOURCE = "EDIT_RESOURCE";
    public static final String BORROW_REQUESTS = "BORROW_REQUESTS";
    public static final String CHAT = "CHAT";
    public static final String INBOX = "INBOX";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Campus Resource Sharing");
        
        // Use true full screen if requested, or maximized with no resizing
        primaryStage.setMaximized(true);
        primaryStage.setResizable(false);
        
        // Initialize with a dummy root, navigation will set the real one
        mainScene = new Scene(new javafx.scene.layout.Region(), 1280, 720);
        
        primaryStage.setScene(mainScene);
        navigate(LOGIN);
        primaryStage.show();
    }

    /**
     * Navigates to a specific route. Replaces the root of the main scene.
     */
    public static void navigate(String viewName) {
        javafx.scene.Parent root;
        
        switch (viewName) {
            case DASHBOARD:
                root = new DashboardView().getView();
                break;
            case BROWSE:
                root = new BrowseResourcesView().getView();
                break;
            case ADD_RESOURCE:
                root = new AddResourceView().getView();
                break;
            case EDIT_RESOURCE:
                root = new EditResourceView().getView();
                break;
            case BORROW_REQUESTS:
                root = new BorrowRequestsView().getView();
                break;
            case CHAT:
                root = new ChatView().getView();
                break;
            case INBOX:
                root = new InboxView().getView();
                break;
            case LOGIN:
                root = new LoginView().getView();
                break;
            case REGISTER:
                root = new RegisterView().getView();
                break;
            default:
                throw new IllegalArgumentException("Unknown view: " + viewName);
        }

        mainScene.setRoot(root);
    }

    public static void logout() {
        SessionManager.getInstance().logout();
        navigate(LOGIN);
    }
}
