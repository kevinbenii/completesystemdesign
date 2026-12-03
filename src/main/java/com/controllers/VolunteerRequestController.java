package com.controllers;

import com.hurricane.model.*;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Controls the volunteer request detail screen, where a volunteer can accept a request.
 */
public class VolunteerRequestController {
    @FXML
    private Label titleLabel;
    @FXML
    private VBox infoCard;
    @FXML
    private Label priorityLabel;
    @FXML
    private Label detailsLabel;
    @FXML
    private Label householdLabel;
    @FXML
    private Label medicalLabel;
    @FXML
    private Label placeLabel;
    @FXML
    private Label submittedLabel;
    @FXML
    private Label errorLabel;
    @FXML
    private Button acceptButton;

    private ReliefRequest request;

    @FXML
    private void initialize() {
        request = App.getSelectedRequest();
        User user = Server.getInstance().getCurrentUser();
        if (request == null || user == null) {
            return;
        }
        boolean open = request.getStatus() == ReliefRequestStatus.OPEN;
        boolean urgent = open && request.needsMedical();

        titleLabel.setText(request.getSubject());
        priorityLabel.setText((urgent ? "High priority · " : "") + UiHelper.requestType(request));
        priorityLabel.getStyleClass().setAll("label", urgent ? "urgent-text" : "type-text");
        infoCard.getStyleClass().add(urgent ? "info-card-urgent" : "info-card-navy");
        detailsLabel.setText(request.getBody());
        householdLabel.setText(UiHelper.householdText(request));
        if (request.needsMedical()) {
            medicalLabel.setText("Medical note: " + request.getMedicalNote());
            medicalLabel.setVisible(true);
            medicalLabel.setManaged(true);
        }
        double miles = user.getLocation().distanceTo(request.getLocation());
        placeLabel.setText(request.getLocation().getCity() + ", " + request.getLocation().getState()
                + " · About " + String.format("%.1f", miles) + " mi away");
        String when = UiHelper.timeAgo(request);
        submittedLabel.setText((when.isEmpty() ? "" : "Submitted " + when + " · ") + UiHelper.requestCode(request));

        // Only open requests can be accepted
        acceptButton.setVisible(open);
        acceptButton.setManaged(open);
    }

    /** Takes the request and opens the matched screen */
    @FXML
    private void handleAccept() {
        Volunteer volunteer = (Volunteer) Server.getInstance().getCurrentUser();
        if (!volunteer.isAvailableToday()) {
            showError("You paused new requests. Turn them back on in your profile.");
            return;
        }
        if (!Server.getInstance().volunteerForRequest(request)) {
            showError("Someone else already took this request.");
            return;
        }
        App.show("volunteer_matched");
    }

    /** Goes back to the volunteer home */
    @FXML
    private void handleBack() {
        App.show("volunteer_home");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
