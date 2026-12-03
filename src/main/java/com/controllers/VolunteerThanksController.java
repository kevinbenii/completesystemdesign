package com.controllers;

import com.hurricane.model.*;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controls the thank you screen shown after a volunteer completes a task.
 */
public class VolunteerThanksController {
    @FXML
    private Label thanksLabel;
    @FXML
    private Label subtitleLabel;
    @FXML
    private Label titleLabel;
    @FXML
    private Label codeLabel;
    @FXML
    private Label peopleLabel;
    @FXML
    private Label whoLabel;

    @FXML
    private void initialize() {
        ReliefRequest request = App.getSelectedRequest();
        User user = Server.getInstance().getCurrentUser();
        if (request == null || user == null) {
            return;
        }
        String who = UiHelper.requesterName(request);
        thanksLabel.setText("Thank you, " + user.getUsername() + "!");
        subtitleLabel.setText("You helped " + who + "'s household get the help they needed.");
        titleLabel.setText(request.getSubject());
        codeLabel.setText("Complete · " + UiHelper.requestCode(request));
        int people = Math.max(1, request.getPeopleCount());
        peopleLabel.setText(people + (people == 1 ? " person" : " people") + " supported");
        whoLabel.setText(who + " · " + request.getLocation().getCity() + ", " + request.getLocation().getState());
    }

    /** Opens the Completed tab of My tasks */
    @FXML
    private void handleCompleted() {
        VolunteerTasksController.open(true);
    }

    /** Goes back to the volunteer home */
    @FXML
    private void handleHome() {
        App.show("volunteer_home");
    }
}
