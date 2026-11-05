package com.studentperformance.util;

import com.studentperformance.model.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Utility class for navigating between JavaFX scenes.
 * Layer: Util
 */
public class SceneNavigator {

    private static Stage primaryStage;
    private static User loggedInUser;

    private SceneNavigator() {
        // Prevent instantiation
    }

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getStage() {
        return primaryStage;
    }

    public static void setLoggedInUser(User user) {
        loggedInUser = user;
    }

    public static User getLoggedInUser() {
        return loggedInUser;
    }

    /**
     * Loads an FXML file, sets up stylesheets, and displays the scene.
     *
     * @param fxmlPath relative path like "fxml/login.fxml" or "/fxml/login.fxml"
     */
    public static void switchTo(String fxmlPath) {
        if (primaryStage == null) {
            System.err.println("Primary stage is not initialized.");
            return;
        }

        String path = fxmlPath.startsWith("/") ? fxmlPath : "/" + fxmlPath;
        try {
            URL resource = SceneNavigator.class.getResource(path);
            if (resource == null) {
                throw new IOException("Cannot find FXML file: " + path);
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            Scene scene = new Scene(root);

            URL cssUrl = SceneNavigator.class.getResource("/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Failed to load scene from " + path + ": " + e.getMessage());
            e.printStackTrace();

            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText("Unable to load screen");
            alert.setContentText("Could not load: " + path + "\nDetails: " + e.getMessage());
            alert.showAndWait();
        }
    }
}
