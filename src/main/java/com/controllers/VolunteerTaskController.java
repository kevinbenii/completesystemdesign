package com.controllers;

import com.hurricane.model.*;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Controls the task detail screen, where a volunteer starts and finishes a task.
 */
public class VolunteerTaskController {
    private static final String RING = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z";
    private static final String RING_DOT = RING + " M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z";

    @FXML
    private VolunteerNavController navController;
    @FXML
    private Label titleLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private VBox infoCard;
    @FXML
    private Label whoLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label notesLabel;
    @FXML
    private Label step1;
    @FXML
    private Label step2;
    @FXML
    private Label step3;
    @FXML
    private Label errorLabel;
    @FXML
    private Button actionButton;
    @FXML
    private Button callButton;
    @FXML
    private Button messageButton;

    private ReliefRequest request;

    @FXML
    private void initialize() {
        navController.setActive("tasks");
        request = App.getSelectedRequest();
        if (request == null) {
            return;
        }
        ReliefRequestStatus status = request.getStatus();
        String who = UiHelper.requesterName(request);

        titleLabel.setText(request.getSubject());
        statusLabel.setText(App.statusText(status));
        whoLabel.setText(who + " · " + UiHelper.householdText(request));
        Location place = request.getLocation();
        addressLabel.setText(place.getAddress() + "\n" + place.getCity() + ", " + place.getState() + " "
                + place.getZipCode());
        notesLabel.setText(request.getBody()
                + (request.needsMedical() ? "\nMedical note: " + request.getMedicalNote() : ""));
        infoCard.getStyleClass().add(status == ReliefRequestStatus.ASSIGNED ? "info-card-orange" : "info-card-navy");
        callButton.setText("Call " + who);
        messageButton.setText(MessagesController.buttonText("Message " + who, request));
        boolean canMessage = Server.getInstance().canMessage(request);
        messageButton.setVisible(canMessage);
        messageButton.setManaged(canMessage);

        // Progress: 0 = assigned, 1 = in progress, 2 = complete
        int step = status == ReliefRequestStatus.ASSIGNED ? 0 : status == ReliefRequestStatus.IN_PROGRESS ? 1 : 2;
        showStep(step1, step > 0, step == 0);
        showStep(step2, step > 1, step == 1);
        showStep(step3, step > 2, false);

        // Assigned tasks can be started, tasks in progress can be completed
        actionButton.setText(step == 0 ? "Start helping" : "Mark complete");
        actionButton.setVisible(step < 2);
        actionButton.setManaged(step < 2);
    }

    /** Starts the task, or finishes it and opens the thank you screen */
    @FXML
    private void handleAction() {
        if (request.getStatus() == ReliefRequestStatus.ASSIGNED) {
            Server.getInstance().startRequest(request);
            App.show("volunteer_task");
        } else if (Server.getInstance().finishRequest(request)) {
            App.show("volunteer_thanks");
        } else {
            errorLabel.setText("Could not update this task.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    // Opens the conversation with the household
    @FXML
    private void handleMessage() {
        MessagesController.open("volunteer_task");
    }

    /** Shows the household's phone number */
    @FXML
    private void handleCall() {
        UiHelper.showCall(request);
    }

    /** Goes back to My tasks */
    @FXML
    private void handleBack() {
        VolunteerTasksController.open(false);
    }

    /** Green check when done, a dot in a ring for the current step, an empty ring for the rest */
    private void showStep(Label step, boolean done, boolean current) {
        String color = done ? "#15803D" : current ? "#0B3C5D" : "#8493A1";
        step.setGraphic(UiHelper.icon(done ? UiHelper.ICON_CHECK : current ? RING_DOT : RING, color));
        step.getStyleClass().setAll("label", current ? "step-current" : done ? "step-done-text" : "step-todo");
    }
}
