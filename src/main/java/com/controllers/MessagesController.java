package com.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.hurricane.model.Message;
import com.hurricane.model.ReliefRequest;
import com.hurricane.model.Server;
import com.hurricane.model.User;
import com.sample.App;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// Messages between a household and the volunteer helping them, for the selected request
public class MessagesController {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a");
    private static final DateTimeFormatter DAY_AND_TIME = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    // The screen to go back to: request details for a household, the task for a volunteer
    private static String backScreen = "home";

    @FXML
    private Label withLabel;
    @FXML
    private ScrollPane scroll;
    @FXML
    private VBox messageList;
    @FXML
    private Label emptyLabel;
    @FXML
    private TextField messageField;
    @FXML
    private Label errorLabel;

    private ReliefRequest request;
    private User me;

    // Opens the conversation for the selected request; Back returns to the given screen
    public static void open(String returnTo) {
        backScreen = returnTo;
        App.show("messages");
    }

    @FXML
    private void initialize() {
        request = App.getSelectedRequest();
        me = Server.getInstance().getCurrentUser();
        if (request == null || me == null) {
            return;
        }
        withLabel.setText("With " + otherPerson() + " · " + request.getSubject());
        showMessages();
    }

    // The other side of the conversation
    private String otherPerson() {
        boolean iAmVolunteer = request.getAssignedVolunteer() != null
                && me.getUsername().equals(request.getAssignedVolunteer().getUsername());
        if (iAmVolunteer)
            return UiHelper.requesterName(request);
        return request.getAssignedVolunteer() == null ? "your volunteer"
                : request.getAssignedVolunteer().getUsername();
    }

    private void showMessages() {
        messageList.getChildren().clear();
        for (Message message : request.getMessages())
            messageList.getChildren().add(bubble(message));
        boolean empty = request.getMessages().isEmpty();
        emptyLabel.setVisible(empty);
        emptyLabel.setManaged(empty);
        // Scroll to the newest message once the list has been laid out
        Platform.runLater(() -> scroll.setVvalue(1.0));
    }

    // My messages on the right in navy, theirs on the left in white
    private VBox bubble(Message message) {
        boolean mine = message.getSender().equals(me.getUsername());
        Label text = new Label(message.getText());
        text.setWrapText(true);
        text.setMaxWidth(250);
        text.getStyleClass().add(mine ? "message-mine" : "message-theirs");
        Label time = new Label(timeText(message));
        time.getStyleClass().add("message-time");
        VBox box = new VBox(4, text, time);
        box.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        HBox.setHgrow(box, javafx.scene.layout.Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    // "2:05 PM" for today, "Nov 30, 2:05 PM" for earlier days
    private String timeText(Message message) {
        boolean today = message.getSentAt().toLocalDate().equals(LocalDate.now());
        return message.getSentAt().format(today ? TIME : DAY_AND_TIME);
    }

    // Sends what is in the box; also runs when Enter is pressed
    @FXML
    private void handleSend() {
        String text = messageField.getText();
        if (text == null || text.isBlank())
            return;
        if (text.trim().length() > Server.MAX_MESSAGE_LENGTH) {
            showError("Messages can be up to " + Server.MAX_MESSAGE_LENGTH + " characters.");
            return;
        }
        if (!Server.getInstance().sendMessage(request, text)) {
            showError("You can message once a volunteer is assigned.");
            return;
        }
        messageField.clear();
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        showMessages();
    }

    private void showError(String error) {
        errorLabel.setText(error);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    @FXML
    private void handleBack() {
        App.show(backScreen);
    }
}
