package com.controllers;

import java.util.Optional;

import com.hurricane.model.Pet;
import com.hurricane.model.ReliefRequest;
import com.hurricane.model.ReliefRequestStatus;
import com.hurricane.model.Server;
import com.hurricane.model.Volunteer;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/**
 * Controls the screen that shows one relief request, its progress and its volunteer.
 */
public class RequestDetailsController {
    private static final String[] STEPS = { "Submitted", "Volunteer assigned", "In progress", "Complete" };
    private static final String[] WAITING = { "Received", "Waiting for a volunteer", "Awaiting pickup",
            "Awaiting delivery" };
    private static final String ICON_PERSON_CHECK = "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 3a4 4 0 1 0 0 8 4 4 0 0 0 0-8z M16 11l2 2 4-4";

    @FXML
    private Label titleLabel;
    @FXML
    private Label metaLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label detailsLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private Label householdLabel;
    @FXML
    private VBox progressBox;
    @FXML
    private HBox volunteerCard;
    @FXML
    private Button cancelButton;

    private ReliefRequest request;

    /** Shows the request that was picked on the previous screen */
    @FXML
    private void initialize() {
        request = App.getSelectedRequest();
        if (request == null) {
            return;
        }
        titleLabel.setText(request.getSubject());
        metaLabel.setText("Request " + UiHelper.requestCode(request) + " · " + UiHelper.requestType(request));
        statusLabel.setText(App.statusText(request.getStatus()));
        statusLabel.setGraphic(UiHelper.icon(ICON_PERSON_CHECK, "#0B3C5D"));
        statusLabel.setGraphicTextGap(8);
        detailsLabel.setText(request.getBody());
        if (request.getLocation() != null) {
            addressLabel.setText(request.getLocation().getAddress() + "\n" + request.getLocation().getCity() + ", "
                    + request.getLocation().getState() + " " + request.getLocation().getZipCode());
        }
        householdLabel.setText(householdText());
        showProgress();
        showVolunteer();

        // A finished request cannot be cancelled
        boolean done = stepIndex() == 3;
        cancelButton.setVisible(!done);
        cancelButton.setManaged(!done);
    }

    /** Asks first, then removes the request and returns to the home screen */
    @FXML
    private void handleCancel() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Cancel this request?", ButtonType.YES,
                ButtonType.NO);
        confirm.setHeaderText(null);
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isPresent() && answer.get() == ButtonType.YES) {
            if (request != null) {
                Server.getInstance().deleteRequest(request);
            }
            App.setSelectedRequest(null);
            App.show("home");
        }
    }

    /** Opens the map for this request */
    @FXML
    private void handleViewMap() {
        App.show("map");
    }

    /** Goes back to the home screen */
    @FXML
    private void handleBack() {
        App.show("home");
    }

    /** Where the request is: 0 submitted, 1 assigned, 2 in progress, 3 complete */
    private int stepIndex() {
        ReliefRequestStatus status = request.getStatus();
        if (status == ReliefRequestStatus.ASSIGNED) {
            return 1;
        }
        if (status == ReliefRequestStatus.IN_PROGRESS) {
            return 2;
        }
        if (status == ReliefRequestStatus.COMPLETE || status == ReliefRequestStatus.RESOLVED) {
            return 3;
        }
        return 0;
    }

    /** Like "3 people · 1 dog · Medical needs noted" */
    private String householdText() {
        int people = Math.max(1, request.getPeopleCount());
        String text = people + (people == 1 ? " person" : " people");
        if (!request.getPets().isEmpty()) {
            Pet first = request.getPets().get(0);
            int count = request.getPets().size();
            text += " · " + count + " " + (count == 1 ? first.getType().toLowerCase() : "pets");
        }
        if (request.needsMedical()) {
            text += " · Medical needs noted";
        }
        return text;
    }

    /** The four-step timeline */
    private void showProgress() {
        int current = stepIndex();
        // The last step is done as soon as it is reached
        boolean allDone = current == 3;
        for (int i = 0; i < STEPS.length; i++) {
            boolean done = i < current || (allDone && i == 3);
            boolean now = i == current && !allDone;

            Label name = new Label(STEPS[i]);
            name.getStyleClass().add(now ? "step-current" : done ? "step-done-text" : "step-todo");
            Label note = new Label(done ? "Done" : now ? "In step now" : WAITING[i]);
            note.getStyleClass().add("member-detail");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox row = new HBox(14, marker(done, now), name, spacer, note);
            row.setAlignment(Pos.CENTER_LEFT);

            VBox item = new VBox(0, row);
            if (i < STEPS.length - 1) {
                Region line = new Region();
                line.setMinWidth(2);
                line.setPrefWidth(2);
                line.setMaxWidth(2);
                line.setMinHeight(22);
                line.setStyle("-fx-background-color: " + (done ? "#15803D" : "#DDE5EC") + ";");
                HBox lineBox = new HBox(line);
                lineBox.setPadding(new javafx.geometry.Insets(0, 0, 0, 12));
                item.getChildren().add(lineBox);
            }
            progressBox.getChildren().add(item);
        }
    }

    /** Green check, navy dot or empty grey circle */
    private StackPane marker(boolean done, boolean now) {
        Circle ring = new Circle(13);
        ring.setFill(javafx.scene.paint.Color.WHITE);
        ring.setStrokeWidth(2);
        ring.setStroke(javafx.scene.paint.Color.web(done ? "#15803D" : now ? "#0B3C5D" : "#8493A1"));
        StackPane marker = new StackPane(ring);
        if (done) {
            marker.getChildren().add(UiHelper.icon("M5 12l5 5 9-10", "#15803D"));
        } else if (now) {
            marker.getChildren().add(new Circle(5, javafx.scene.paint.Color.web("#0B3C5D")));
        }
        marker.setMinSize(26, 26);
        marker.setMaxSize(26, 26);
        return marker;
    }

    /** The volunteer card, or a note that we are still matching */
    private void showVolunteer() {
        Volunteer volunteer = request.getAssignedVolunteer();
        StackPane badge = new StackPane(UiHelper.icon(ICON_PERSON_CHECK, "#0B3C5D"));
        badge.setMinSize(56, 56);
        badge.setMaxSize(56, 56);
        badge.setStyle("-fx-background-color: #E3ECF3; -fx-background-radius: 999;");

        Label name = new Label(volunteer == null ? "Finding a volunteer" : volunteer.getUsername());
        name.getStyleClass().add("volunteer-name");
        Label detail = new Label(volunteer == null ? "We are matching you with a nearby volunteer."
                : "Volunteer · " + volunteer.getPhoneNumber());
        detail.getStyleClass().add("member-detail");
        detail.setWrapText(true);
        VBox text = new VBox(4, name, detail);
        HBox.setHgrow(text, Priority.ALWAYS);
        volunteerCard.getChildren().addAll(badge, text);
    }
}
