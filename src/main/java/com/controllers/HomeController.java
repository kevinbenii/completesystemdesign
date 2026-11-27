package com.controllers;

import com.hurricane.model.Hurricane;
import com.hurricane.model.ReliefRequest;
import com.hurricane.model.ReliefRequestStatus;
import com.hurricane.model.Server;
import com.hurricane.model.User;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Controls the victim home screen: greeting, storm alert and the victim's requests.
 */
public class HomeController {
    @FXML
    private Label greetingLabel;
    @FXML
    private VBox stormHolder;
    @FXML
    private Label countLabel;
    @FXML
    private VBox requestList;
    @FXML
    private Label emptyLabel;
    @FXML
    private HBox nav;

    /** Shows the greeting, the storm alert and the victim's requests */
    @FXML
    private void initialize() {
        UiHelper.fillNav(nav, "home");
        User user = Server.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        greetingLabel.setText("Hello, " + user.getUsername());

        Hurricane storm = UiHelper.findStorm(user);
        if (storm != null) {
            stormHolder.getChildren().add(UiHelper.stormCard(storm));
        }

        int count = 0;
        for (ReliefRequest request : Server.getInstance().getAllRequests()) {
            if (request.getRequester() != null && user.getUsername().equals(request.getRequester().getUsername())) {
                requestList.getChildren().add(requestCard(request));
                count++;
            }
        }
        countLabel.setText(count + (count == 1 ? " request" : " requests"));
        emptyLabel.setVisible(count == 0);
        emptyLabel.setManaged(count == 0);
    }

    /** Opens the create request screen */
    @FXML
    private void handleRequestHelp() {
        App.show("create_request");
    }

    /** A tappable card for one request */
    private HBox requestCard(ReliefRequest request) {
        ReliefRequestStatus status = request.getStatus();
        boolean done = status == ReliefRequestStatus.COMPLETE || status == ReliefRequestStatus.RESOLVED;
        boolean open = status == ReliefRequestStatus.OPEN;
        String kind = done ? "complete" : open ? "open" : "active";

        Label title = new Label(request.getSubject());
        title.setWrapText(true);
        title.getStyleClass().add("request-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox titleRow = new HBox(8, title, spacer, UiHelper.icon(UiHelper.ICON_CHEVRON, "#0B3C5D"));
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label meta = new Label(UiHelper.requestCode(request) + " · " + UiHelper.requestType(request));
        meta.getStyleClass().add("member-detail");

        Label chipText = new Label(App.statusText(status));
        chipText.getStyleClass().addAll("status-pill", "status-pill-" + kind);
        chipText.setGraphic(UiHelper.icon(done ? UiHelper.ICON_CHECK : UiHelper.ICON_CLOCK,
                done ? "#15803D" : open ? "#7C4A03" : "#0B3C5D"));
        chipText.setGraphicTextGap(8);

        Label note = new Label(noteFor(request));
        note.setWrapText(true);
        note.getStyleClass().add("member-detail");

        VBox body = new VBox(8, titleRow, meta, chipText, note);
        HBox.setHgrow(body, Priority.ALWAYS);
        HBox card = new HBox(body);
        card.getStyleClass().addAll("request-card", "request-card-" + kind);
        card.setOnMouseClicked(e -> {
            App.setSelectedRequest(request);
            App.show("request_details");
        });
        return card;
    }

    private String noteFor(ReliefRequest request) {
        switch (request.getStatus()) {
        case OPEN:
            return "Matching with a nearby volunteer.";
        case ASSIGNED:
            return request.getAssignedVolunteer() == null ? "A volunteer is on the way."
                    : request.getAssignedVolunteer().getUsername() + " is helping you.";
        case IN_PROGRESS:
            return "Your volunteer is working on this now.";
        case RESOLVED:
        case COMPLETE:
            return "This request is complete.";
        default:
            return "This request was removed.";
        }
    }
}
