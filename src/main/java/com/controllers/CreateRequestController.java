package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.FamilyMember;
import com.hurricane.model.Pet;
import com.hurricane.model.ReliefRequest;
import com.hurricane.model.Server;
import com.hurricane.model.Skill;
import com.hurricane.model.User;
import com.hurricane.model.Victim;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/**
 * Controls the create relief request screen.
 */
public class CreateRequestController {
    /** Types of help in the order the prototype shows them */
    private static final Skill[] TYPES = { Skill.WATER, Skill.FOOD, Skill.MEDICAL, Skill.TRANSPORTATION,
            Skill.CHILDCARE, Skill.EVACUATION, Skill.DEBRIS_REMOVAL, Skill.OTHER };
    private static final String CHECK = "M20 6 9 17l-5-5";

    @FXML
    private TextField subjectField;
    @FXML
    private TextArea detailsArea;
    @FXML
    private GridPane typeGrid;
    @FXML
    private Label addressLabel;
    @FXML
    private Label householdLabel;
    @FXML
    private Label errorLabel;

    private final ToggleGroup types = new ToggleGroup();
    private Victim victim;

    /** Adds a button for each type of help and shows the address and household */
    @FXML
    private void initialize() {
        for (int i = 0; i < TYPES.length; i++) {
            ToggleButton button = new ToggleButton(UiHelper.skillName(TYPES[i]));
            button.setToggleGroup(types);
            button.setUserData(TYPES[i]);
            button.setMaxWidth(Double.MAX_VALUE);
            button.getStyleClass().add("type-chip");
            // A check mark shows on the chosen type
            button.selectedProperty().addListener((obs, was, now) -> button
                    .setGraphic(now ? UiHelper.icon(CHECK, "#0B3C5D") : null));
            GridPane.setHgrow(button, Priority.ALWAYS);
            typeGrid.add(button, i % 2, i / 2);
        }
        // Both columns share the width evenly
        javafx.scene.layout.ColumnConstraints column = new javafx.scene.layout.ColumnConstraints();
        column.setPercentWidth(50);
        typeGrid.getColumnConstraints().addAll(column, column);

        User user = Server.getInstance().getCurrentUser();
        if (user instanceof Victim) {
            victim = (Victim) user;
            addressLabel.setText(victim.getLocation().getAddress() + " · " + victim.getLocation().getCity() + "\n"
                    + victim.getLocation().getState() + " " + victim.getLocation().getZipCode());
            householdLabel.setText("For your household: " + householdText());
        }
    }

    /** Sends the request and opens its details */
    @FXML
    private void handleSubmit() {
        String subject = subjectField.getText().trim();
        String details = detailsArea.getText().trim();
        if (subject.isEmpty()) {
            showError("Enter a subject.");
            return;
        }
        if (details.isEmpty()) {
            showError("Tell volunteers what you need in the details.");
            return;
        }
        if (types.getSelectedToggle() == null) {
            showError("Choose a type of help.");
            return;
        }

        ArrayList<Skill> skills = new ArrayList<Skill>();
        skills.add((Skill) types.getSelectedToggle().getUserData());

        ReliefRequest request = Server.getInstance().submitFamilyRequest(subject, details, skills, medicalNotes());
        if (request == null) {
            showError("Could not send the request.");
            return;
        }
        App.setSelectedRequest(request);
        App.show("request_details");
    }

    /** Goes back to the home screen */
    @FXML
    private void handleBack() {
        App.show("home");
    }

    /** Like "3 people · 1 dog" */
    private String householdText() {
        int people = Math.max(1, victim.getFamilyMembers().size());
        String text = people + (people == 1 ? " person" : " people");
        ArrayList<Pet> pets = victim.getPets();
        if (!pets.isEmpty()) {
            text += " · " + pets.size() + " " + (pets.size() == 1 ? pets.get(0).getType().toLowerCase()
                    : "pets");
        }
        return text;
    }

    /** Medical notes of everyone in the household, joined together */
    private String medicalNotes() {
        ArrayList<String> notes = new ArrayList<String>();
        if (victim != null) {
            for (FamilyMember member : victim.getFamilyMembers()) {
                if (!member.getMedicalNote().isEmpty()) {
                    notes.add(member.getName() + ": " + member.getMedicalNote());
                }
            }
        }
        return String.join("; ", notes);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
