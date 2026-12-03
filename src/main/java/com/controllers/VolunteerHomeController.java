package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.*;
import com.sample.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Controls the volunteer home screen: storm alert and nearby requests.
 */
public class VolunteerHomeController {
    @FXML
    private Label greetingLabel;
    @FXML
    private VBox inboxHolder;
    @FXML
    private StormCardController stormController;
    @FXML
    private VolunteerNavController navController;
    @FXML
    private ToggleButton matchTab;
    @FXML
    private ToggleButton allTab;
    @FXML
    private VBox requestList;
    @FXML
    private Label emptyLabel;
    @FXML
    private Label radiusLabel;
    @FXML
    private Button matchedButton;

    private Volunteer volunteer;

    @FXML
    private void initialize() {
        navController.setActive("home");
        if (!(Server.getInstance().getCurrentUser() instanceof Volunteer)) {
            return;
        }
        volunteer = (Volunteer) Server.getInstance().getCurrentUser();
        greetingLabel.setText("Hello, " + volunteer.getUsername());
        MessagesController.showInbox(inboxHolder, "volunteer_home");
        radiusLabel.setText("Within " + volunteer.getTravelMiles() + " miles of " + volunteer.getLocation().getCity()
                + ", " + volunteer.getLocation().getState());

        Hurricane storm = UiHelper.findStorm(volunteer);
        if (storm != null) {
            stormController.show(storm);
        }
        matchedButton.setVisible(hasActiveTask());
        matchedButton.setManaged(hasActiveTask());
        showRequests();
    }

    /** Opens My tasks */
    @FXML
    private void handleMatched() {
        VolunteerTasksController.open(false);
    }

    /** Switches between "Matches my skills" and "All nearby" */
    @FXML
    private void handleTab(ActionEvent event) {
        // Clicking the chosen tab again must not leave both tabs off
        if (!matchTab.isSelected() && !allTab.isSelected()) {
            ((ToggleButton) event.getSource()).setSelected(true);
        }
        showRequests();
    }

    /** Lists the requests inside the travel distance, nearest first */
    private void showRequests() {
        requestList.getChildren().clear();
        ArrayList<ReliefRequest> requests = new ArrayList<ReliefRequest>(Server.getInstance().getAllRequests());
        requests.sort((a, b) -> Double.compare(miles(a), miles(b)));

        for (ReliefRequest request : requests) {
            boolean open = request.getStatus() == ReliefRequestStatus.OPEN;
            boolean active = open || request.getStatus() == ReliefRequestStatus.ASSIGNED
                    || request.getStatus() == ReliefRequestStatus.IN_PROGRESS;
            if (!active || miles(request) > volunteer.getTravelMiles()) {
                continue;
            }
            if (matchTab.isSelected() && !(open && matchesSkills(request))) {
                continue;
            }
            requestList.getChildren().add(card(request));
        }

        boolean empty = requestList.getChildren().isEmpty();
        emptyLabel.setText(matchTab.isSelected() ? "No open requests match your skills nearby."
                : "No requests within your travel distance.");
        emptyLabel.setVisible(empty);
        emptyLabel.setManaged(empty);
    }

    /** One request card: title, distance, status chip and type */
    private VBox card(ReliefRequest request) {
        boolean open = request.getStatus() == ReliefRequestStatus.OPEN;
        boolean urgent = open && request.needsMedical();
        String kind = urgent ? "urgent" : open ? "open" : "active";

        Label title = new Label(request.getSubject());
        title.getStyleClass().add("request-title");
        title.setWrapText(true);

        int people = Math.max(1, request.getPeopleCount());
        String ago = UiHelper.timeAgo(request);
        Label meta = new Label(String.format("%.1f mi · %d %s", miles(request), people,
                people == 1 ? "person" : "people") + (ago.isEmpty() ? "" : " · " + ago));
        meta.getStyleClass().add("member-detail");

        Label chip = new Label(urgent ? "High priority" : open ? "Needs help" : "Volunteer assigned");
        chip.getStyleClass().addAll("status-pill", "status-pill-" + kind);

        String reason = !open ? "Already being helped" : matchesSkills(request) ? "Matches your skills" : "Open";
        Label note = new Label(UiHelper.requestType(request) + " · " + reason);
        note.getStyleClass().add("member-detail");

        VBox card = new VBox(8, title, meta, chip, note);
        card.getStyleClass().addAll("request-card", "request-card-" + kind);
        // Open requests can be accepted; this volunteer's own tasks open the task screen
        if (open || isMine(request)) {
            card.setOnMouseClicked(e -> {
                App.setSelectedRequest(request);
                App.show(open ? "volunteer_request" : "volunteer_task");
            });
        }
        return card;
    }

    /** True when this volunteer has a request assigned or in progress */
    private boolean hasActiveTask() {
        for (ReliefRequest request : Server.getInstance().getAllRequests()) {
            boolean active = request.getStatus() == ReliefRequestStatus.ASSIGNED
                    || request.getStatus() == ReliefRequestStatus.IN_PROGRESS;
            if (active && isMine(request)) {
                return true;
            }
        }
        return false;
    }

    private boolean isMine(ReliefRequest request) {
        return request.getAssignedVolunteer() != null
                && request.getAssignedVolunteer().getUsername().equals(volunteer.getUsername());
    }

    private double miles(ReliefRequest request) {
        return volunteer.getLocation().distanceTo(request.getLocation());
    }

    private boolean matchesSkills(ReliefRequest request) {
        for (Skill skill : volunteer.getSkills()) {
            if (request.needsSkill(skill)) {
                return true;
            }
        }
        return false;
    }
}
