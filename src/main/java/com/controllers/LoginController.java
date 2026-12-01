package com.controllers;

import com.hurricane.model.Server;
import com.hurricane.model.Volunteer;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.shape.SVGPath;

/**
 * Controls the log in screen.
 */
public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordText;
    @FXML
    private SVGPath eyeSlash;
    @FXML
    private Label errorLabel;

    /** Keeps the shown password text and the hidden password dots in sync */
    @FXML
    private void initialize() {
        passwordText.textProperty().bindBidirectional(passwordField.textProperty());
    }

    /** Logs in and opens the home screen */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            showError("Enter your username and password.");
            return;
        }
        if (Server.getInstance().login(username, password)) {
            // Volunteers have their own home screen
            App.show(Server.getInstance().getCurrentUser() instanceof Volunteer ? "volunteer_home" : "home");
        } else {
            showError("Username or password is incorrect.");
        }
    }

    /** Shows or hides the password */
    @FXML
    private void handleTogglePassword() {
        boolean show = !passwordText.isVisible();
        passwordText.setVisible(show);
        passwordText.setManaged(show);
        passwordField.setVisible(!show);
        passwordField.setManaged(!show);
        eyeSlash.setVisible(!show);
    }

    /** Opens the create account screen */
    @FXML
    private void handleCreateAccount() {
        App.show("create_account");
    }

    /** Opens the volunteer sign up screen */
    @FXML
    private void handleBecomeVolunteer() {
        App.show("volunteer_signup");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
