package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.*;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Controls the volunteer profile screen: details, skills, availability and log out.
 */
public class VolunteerProfileController {
    @FXML
    private VolunteerNavController navController;
    @FXML
    private Label nameLabel;
    @FXML
    private Label contactLabel;
    @FXML
    private Label placeLabel;
    @FXML
    private Label skillsLabel;
    @FXML
    private Label distanceLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label hoursLabel;
    @FXML
    private ToggleButton availableToggle;

    @FXML
    private void initialize() {
        navController.setActive("profile");
        if (!(Server.getInstance().getCurrentUser() instanceof Volunteer)) {
            return;
        }
        Volunteer volunteer = (Volunteer) Server.getInstance().getCurrentUser();
        nameLabel.setText(volunteer.getUsername());
        contactLabel.setText("@" + volunteer.getUsername() + " · " + volunteer.getPhoneNumber());
        placeLabel.setText(volunteer.getLocation().getCity() + ", " + volunteer.getLocation().getState());

        ArrayList<String> skills = new ArrayList<String>();
        for (Skill skill : volunteer.getSkills()) {
            skills.add(UiHelper.skillName(skill));
        }
        skillsLabel.setText(String.join(" · ", skills));
        distanceLabel.setText("Travel distance · Up to " + volunteer.getTravelMiles() + " miles");

        availableToggle.setSelected(volunteer.isAvailableToday());
        showAvailability();
    }

    /** Pauses or resumes new matches and saves the choice */
    @FXML
    private void handleAvailability() {
        Server.getInstance().setVolunteerAvailable(availableToggle.isSelected());
        showAvailability();
    }

    /** Logs out and returns to log in */
    @FXML
    private void handleLogout() {
        Server.getInstance().logout();
        App.show("login");
    }

    private void showAvailability() {
        boolean on = availableToggle.isSelected();
        availableToggle.setText(on ? "On" : "Off");
        statusLabel.setText(on ? "Available for new requests" : "Paused for new requests");
        statusLabel.getStyleClass().setAll("label", on ? "available-text" : "paused-text");
        hoursLabel.setText(on ? "Today · 9:00 AM–5:00 PM" : "Your accepted tasks are still available.");
    }
}
