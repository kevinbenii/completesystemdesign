package com.controllers;

import com.hurricane.model.*;
import com.sample.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Controls the My tasks screen: the requests a volunteer took, active or completed.
 */
public class VolunteerTasksController {
    // Which tab to show when the screen opens
    private static boolean showCompleted;

    @FXML
    private VolunteerNavController navController;
    @FXML
    private Label subtitleLabel;
    @FXML
    private ToggleButton activeTab;
    @FXML
    private ToggleButton doneTab;
    @FXML
    private VBox taskList;
    @FXML
    private Label emptyLabel;
    @FXML
    private Label tipTitle;
    @FXML
    private Label tipText;

    private Volunteer volunteer;

    /** Opens the screen on the Active or the Completed tab */
    public static void open(boolean completed) {
        showCompleted = completed;
        App.show("volunteer_tasks");
    }

    @FXML
    private void initialize() {
        navController.setActive("tasks");
        if (!(Server.getInstance().getCurrentUser() instanceof Volunteer)) {
            return;
        }
        volunteer = (Volunteer) Server.getInstance().getCurrentUser();
        doneTab.setSelected(showCompleted);
        activeTab.setSelected(!showCompleted);
        showTasks();
    }

    /** Switches between the Active and Completed tabs */
    @FXML
    private void handleTab(ActionEvent event) {
        // Clicking the chosen tab again must not leave both tabs off
        if (!activeTab.isSelected() && !doneTab.isSelected()) {
            ((ToggleButton) event.getSource()).setSelected(true);
        }
        showTasks();
    }

    /** Lists this volunteer's tasks for the chosen tab */
    private void showTasks() {
        taskList.getChildren().clear();
        boolean completed = doneTab.isSelected();
        for (ReliefRequest request : Server.getInstance().getAllRequests()) {
            ReliefRequestStatus status = request.getStatus();
            boolean done = status == ReliefRequestStatus.COMPLETE || status == ReliefRequestStatus.RESOLVED;
            boolean active = status == ReliefRequestStatus.ASSIGNED || status == ReliefRequestStatus.IN_PROGRESS;
            if (isMine(request) && (completed ? done : active)) {
                taskList.getChildren().add(card(request));
            }
        }

        int count = taskList.getChildren().size();
        subtitleLabel.setText(completed ? "The help you've delivered"
                : count + " active household " + (count == 1 ? "request" : "requests"));
        emptyLabel.setText(completed ? "No completed tasks yet." : "No active tasks. Accept one from Home.");
        emptyLabel.setVisible(count == 0);
        emptyLabel.setManaged(count == 0);
        tipTitle.setText(completed ? "Every delivery matters" : "Keep your household updated");
        tipText.setText(completed ? "Your time and care helped a household stay safe."
                : "Start the task when you are ready to help. Mark it complete only after delivery.");
    }

    /** One task card: title, who and how far, status chip and a short note */
    private VBox card(ReliefRequest request) {
        ReliefRequestStatus status = request.getStatus();
        boolean assigned = status == ReliefRequestStatus.ASSIGNED;
        boolean working = status == ReliefRequestStatus.IN_PROGRESS;
        String kind = assigned ? "open" : working ? "active" : "complete";

        Label title = new Label(request.getSubject());
        title.getStyleClass().add("request-title");
        title.setWrapText(true);

        double miles = volunteer.getLocation().distanceTo(request.getLocation());
        Label meta = new Label(String.format("%s · %.1f mi · %s", UiHelper.requesterName(request), miles,
                UiHelper.householdText(request)));
        meta.getStyleClass().add("member-detail");

        Label chip = new Label(App.statusText(status));
        chip.getStyleClass().addAll("status-pill", "status-pill-" + kind);

        Label note = new Label(assigned ? "Ready when you are. Start helping."
                : working ? "You are helping this household now." : "Delivered. Thank you for helping.");
        note.getStyleClass().add("member-detail");

        VBox card = new VBox(8, title, meta, chip, note);
        card.getStyleClass().addAll("request-card", "request-card-" + kind);
        card.setOnMouseClicked(e -> {
            App.setSelectedRequest(request);
            App.show("volunteer_task");
        });
        return card;
    }

    private boolean isMine(ReliefRequest request) {
        return request.getAssignedVolunteer() != null
                && request.getAssignedVolunteer().getUsername().equals(volunteer.getUsername());
    }
}
