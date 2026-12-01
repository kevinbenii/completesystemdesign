package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.*;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Controls the volunteer sign up screen, which has two steps:
 * account, then skills, travel distance and availability.
 */
public class VolunteerSignupController {
    /** Skills a volunteer can offer, in the order the prototype shows them */
    private static final Skill[] SKILLS = { Skill.WATER, Skill.FOOD, Skill.MEDICAL, Skill.TRANSPORTATION,
            Skill.DEBRIS_REMOVAL };
    private static final int[] DISTANCES = { 5, 10, 25 };

    // Volunteers do not give an address, so they start in the middle of Columbia, SC
    private static final Location DEFAULT_LOCATION = new Location("Columbia", "Columbia", "SC", "29201", 34.0007,
            -81.0348);

    @FXML
    private Button backButton;
    @FXML
    private Label titleLabel;
    @FXML
    private Label stepLabel;
    @FXML
    private Region bar1;
    @FXML
    private Region bar2;
    @FXML
    private VBox step1;
    @FXML
    private VBox step2;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private VBox rulesBox;
    @FXML
    private TextField phoneField;
    @FXML
    private FlowPane skillBox;
    @FXML
    private HBox distanceBox;
    @FXML
    private HBox availabilityBox;
    @FXML
    private Label errorLabel;
    @FXML
    private Button nextButton;

    private final ToggleGroup distances = new ToggleGroup();
    private final ToggleGroup availability = new ToggleGroup();
    private int step = 1;

    @FXML
    private void initialize() {
        for (Skill skill : SKILLS) {
            ToggleButton button = pill(UiHelper.skillName(skill), skill, null);
            skillBox.getChildren().add(button);
        }
        for (int miles : DISTANCES) {
            ToggleButton button = pill(miles + " mi", miles, distances);
            button.setSelected(miles == 10);
            distanceBox.getChildren().add(button);
            HBox.setHgrow(button, Priority.ALWAYS);
        }
        ToggleButton yes = pill("Available today", true, availability);
        ToggleButton no = pill("Not today", false, availability);
        yes.setSelected(true);
        availabilityBox.getChildren().addAll(yes, no);
        HBox.setHgrow(yes, Priority.ALWAYS);
        HBox.setHgrow(no, Priority.ALWAYS);
        rulesBox.getChildren().add(UiHelper.passwordRequirements(passwordField, confirmField));
        showStep(1);
    }

    /** Goes to step 2, or creates the account on the last step */
    @FXML
    private void handleNext() {
        hideError();
        if (step == 1) {
            if (usernameField.getText().trim().isEmpty() || passwordField.getText().isEmpty()) {
                showError("Enter a username and a password.");
                return;
            }
            if (PasswordRules.check(passwordField.getText()) != null) {
                showError("Your password doesn't meet the requirements.");
                return;
            }
            if (!PasswordRules.matches(passwordField.getText(), confirmField.getText())) {
                showError("Passwords do not match.");
                return;
            }
            if (phoneField.getText().trim().isEmpty()) {
                showError("Enter a phone number.");
                return;
            }
            showStep(2);
        } else {
            createAccount();
        }
    }

    /** Goes back a step, or to log in from step 1 */
    @FXML
    private void handleBack() {
        hideError();
        if (step == 1) {
            App.show("login");
        } else {
            showStep(1);
        }
    }

    private void createAccount() {
        ArrayList<Skill> skills = new ArrayList<Skill>();
        for (Node node : skillBox.getChildren()) {
            ToggleButton button = (ToggleButton) node;
            if (button.isSelected()) {
                skills.add((Skill) button.getUserData());
            }
        }
        if (skills.isEmpty()) {
            showError("Choose at least one skill.");
            return;
        }

        Volunteer volunteer = new Volunteer(usernameField.getText().trim(), passwordField.getText(),
                phoneField.getText().trim(), DEFAULT_LOCATION, skills);
        volunteer.setTravelMiles((Integer) distances.getSelectedToggle().getUserData());
        volunteer.setAvailableToday((Boolean) availability.getSelectedToggle().getUserData());

        if (Server.getInstance().registerUser(volunteer)) {
            Server.getInstance().login(volunteer.getUsername(), volunteer.getPassword());
            App.show("volunteer_home");
        } else {
            showStep(1);
            showError("Could not create the account. Try another username.");
        }
    }

    private void showStep(int number) {
        step = number;
        step1.setVisible(number == 1);
        step1.setManaged(number == 1);
        step2.setVisible(number == 2);
        step2.setManaged(number == 2);
        titleLabel.setText(number == 1 ? "Become a volunteer" : "How can you help?");
        stepLabel.setText("Step " + number + " of 2 · Volunteer");
        backButton.setText(number == 1 ? "←  Welcome" : "←  Back");
        nextButton.setText(number == 1 ? "Continue" : "Find nearby requests");
        bar2.getStyleClass().remove("step-bar-done");
        bar1.getStyleClass().remove("step-bar-done");
        bar1.getStyleClass().add("step-bar-done");
        if (number == 2) {
            bar2.getStyleClass().add("step-bar-done");
        }
    }

    /** Rounded choice button; a group makes it single choice */
    private ToggleButton pill(String text, Object value, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setUserData(value);
        button.getStyleClass().add("pill-toggle");
        button.setMaxWidth(Double.MAX_VALUE);
        if (group != null) {
            button.setToggleGroup(group);
        }
        return button;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
