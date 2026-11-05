package com.studentperformance;

import com.studentperformance.util.DatabaseConnection;
import com.studentperformance.util.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main application entry point for the Student Performance Tracking & Early Warning System.
 * Layer: Presentation Root
 */
public class Main extends Application {

    @Override
    public void init() {
        // Initialize database connection and load schema/seed data
        DatabaseConnection.getInstance();
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Student Performance Tracking & Early Warning System");
        primaryStage.setWidth(1100);
        primaryStage.setHeight(720);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        SceneNavigator.setStage(primaryStage);
        SceneNavigator.switchTo("fxml/login.fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
