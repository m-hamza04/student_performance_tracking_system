package com.studentperformance.controller;

import com.studentperformance.model.User;
import com.studentperformance.service.LoginService;
import com.studentperformance.util.SceneNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for the user login view.
 * Layer: Controller
 */
public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final LoginService loginService;

    public LoginController() {
        this.loginService = new LoginService();
    }

    @FXML
    public void initialize() {
        if (errorLabel != null) {
            errorLabel.setText("");
        }
    }

    @FXML
    private void handleLogin() {
        String email = (emailField != null && emailField.getText() != null) ? emailField.getText().trim() : "";
        String password = (passwordField != null && passwordField.getText() != null) ? passwordField.getText().trim() : "";

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both email and password.");
            return;
        }

        User user = loginService.login(email, password);
        if (user == null) {
            errorLabel.setText("Invalid email or password. Please try again.");
            return;
        }

        SceneNavigator.setLoggedInUser(user);
        SceneNavigator.switchTo("fxml/dashboard.fxml");
    }
}
