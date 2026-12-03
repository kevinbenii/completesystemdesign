package com.controllers;

import com.hurricane.model.*;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Controls the "You're matched" screen shown after a volunteer accepts a request.
 */
public class VolunteerMatchedController {
    @FXML
    private Label subtitleLabel;
    @FXML
    private Label titleLabel;
    @FXML
    private Label whoLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private Button callButton;

    private ReliefRequest request;

    @FXML
    private void initialize() {
        request = App.getSelectedRequest();
        if (request == null) {
            return;
        }
        String who = UiHelper.requesterName(request);
        subtitleLabel.setText(who + "'s household has been notified. Thank you for helping.");
        titleLabel.setText(request.getSubject());
        whoLabel.setText(who + " · " + UiHelper.householdText(request));
        Location place = request.getLocation();
        addressLabel.setText(place.getAddress() + "\n" + place.getCity() + ", " + place.getState() + " "
                + place.getZipCode());
        if (request.getRequester() != null) {
            phoneLabel.setText(request.getRequester().getPhoneNumber());
        }
        callButton.setText("Call " + who);
    }

    /** Shows the household's phone number */
    @FXML
    private void handleCall() {
        UiHelper.showCall(request);
    }

    /** Opens the volunteer's active tasks */
    @FXML
    private void handleViewTasks() {
        VolunteerTasksController.open(false);
    }
}
