package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.FamilyMember;
import com.hurricane.model.Location;
import com.hurricane.model.Pet;
import com.hurricane.model.Server;
import com.location.Address;
import com.location.Coordinates;
import com.location.MapTools;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

/**
 * Controls the create account screen, which has three steps:
 * account, address, household.
 */
public class CreateAccountController {
    private static final String[] STATES = { "AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA", "HI", "ID",
            "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD", "MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV", "NH",
            "NJ", "NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC", "SD", "TN", "TX", "UT", "VT", "VA",
            "WA", "WV", "WI", "WY" };
    private static final String PENCIL = "M17 3a2.85 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z";
    private static final String[] STEP_NAMES = { "Account", "Address", "Household" };

    @FXML
    private Button backButton;
    @FXML
    private Label stepLabel;
    @FXML
    private Region bar1;
    @FXML
    private Region bar2;
    @FXML
    private Region bar3;
    @FXML
    private VBox step1;
    @FXML
    private VBox step2;
    @FXML
    private VBox step3;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField streetField;
    @FXML
    private TextField cityField;
    @FXML
    private ComboBox<String> stateBox;
    @FXML
    private TextField zipField;
    @FXML
    private Label countLabel;
    @FXML
    private VBox memberList;
    @FXML
    private TextField memberNameField;
    @FXML
    private TextField memberAgeField;
    @FXML
    private TextField memberMedicalField;
    @FXML
    private Button addMemberButton;
    @FXML
    private VBox petList;
    @FXML
    private TextField petNameField;
    @FXML
    private ComboBox<String> petTypeBox;
    @FXML
    private Button addPetButton;
    @FXML
    private Label errorLabel;
    @FXML
    private Button nextButton;
    @FXML
    private Label noteLabel;

    private final ArrayList<FamilyMember> family = new ArrayList<>();
    private final ArrayList<Pet> pets = new ArrayList<>();
    private int step = 1;

    @FXML
    private void initialize() {
        stateBox.getItems().addAll(STATES);
        stateBox.setValue("SC");
        petTypeBox.getItems().addAll("Dog", "Cat", "Other");
        petTypeBox.setValue("Dog");
        showStep(1);
    }

    /** Goes to the next step, or creates the account on the last step */
    @FXML
    private void handleNext() {
        hideError();
        if (step == 1 && !checkAccount()) {
            return;
        }
        if (step == 2 && !checkAddress()) {
            return;
        }
        if (step < 3) {
            showStep(step + 1);
        } else {
            createAccount();
        }
    }

    /** Goes to the step before, or back to log in from step 1 */
    @FXML
    private void handleBack() {
        hideError();
        if (step == 1) {
            App.show("login");
        } else {
            showStep(step - 1);
        }
    }

    /** Adds a person from the form to the household list */
    @FXML
    private void handleAddMember() {
        hideError();
        String name = memberNameField.getText().trim();
        if (name.isEmpty()) {
            showError("Enter the person's name.");
            return;
        }
        int age;
        try {
            age = Integer.parseInt(memberAgeField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Enter the person's age as a number.");
            return;
        }
        if (age < 0 || age > 120) {
            showError("Enter an age between 0 and 120.");
            return;
        }
        family.add(new FamilyMember(name, age, memberMedicalField.getText().trim()));
        memberNameField.clear();
        memberAgeField.clear();
        memberMedicalField.clear();
        refreshHousehold();
    }

    /** Adds a pet from the form to the pet list */
    @FXML
    private void handleAddPet() {
        hideError();
        String name = petNameField.getText().trim();
        if (name.isEmpty()) {
            showError("Enter your pet's name.");
            return;
        }
        pets.add(new Pet(name, petTypeBox.getValue()));
        petNameField.clear();
        refreshHousehold();
    }

    private boolean checkAccount() {
        if (usernameField.getText().trim().isEmpty() || passwordField.getText().isEmpty()) {
            showError("Enter a username and a password.");
            return false;
        }
        if (!passwordField.getText().equals(confirmField.getText())) {
            showError("Passwords do not match.");
            return false;
        }
        if (phoneField.getText().trim().isEmpty()) {
            showError("Enter a phone number.");
            return false;
        }
        return true;
    }

    private boolean checkAddress() {
        if (streetField.getText().trim().isEmpty() || cityField.getText().trim().isEmpty()
                || zipField.getText().trim().isEmpty()) {
            showError("Enter your street address, city and ZIP code.");
            return false;
        }
        return true;
    }

    private void createAccount() {
        String street = streetField.getText().trim();
        String city = cityField.getText().trim();
        String state = stateBox.getValue();
        String zip = zipField.getText().trim();

        // Look up map coordinates; falls back to 0, 0 if there is no key or no network
        double latitude = 0;
        double longitude = 0;
        try {
            Coordinates found = MapTools.getInstance().getCoordinates(new Address(street, city, state, zip));
            latitude = found.getLatitude();
            longitude = found.getLongitude();
        } catch (Exception e) {
            System.out.println("Could not find map coordinates: " + e.getMessage());
        }

        Location location = new Location(street, city, state, zip, latitude, longitude);
        boolean created = Server.getInstance().createFamilyAccount(usernameField.getText().trim(),
                passwordField.getText(), phoneField.getText().trim(), location, family, pets);
        if (created) {
            App.show("login");
        } else {
            showStep(1);
            showError("Could not create the account. Try another username.");
        }
    }

    private void showStep(int number) {
        step = number;
        step1.setVisible(number == 1);
        step1.setManaged(number == 1);
        step2.setVisible(number == 2);
        step2.setManaged(number == 2);
        step3.setVisible(number == 3);
        step3.setManaged(number == 3);
        noteLabel.setVisible(number == 2);
        noteLabel.setManaged(number == 2);

        stepLabel.setText("Step " + number + " of 3 · " + STEP_NAMES[number - 1]);
        backButton.setText(number == 1 ? "←  Log in" : "←  Back");
        nextButton.setText(number == 3 ? "Create account" : "Continue");
        setBar(bar1, number >= 1);
        setBar(bar2, number >= 2);
        setBar(bar3, number >= 3);
        if (number == 3) {
            refreshHousehold();
        }
    }

    private void setBar(Region bar, boolean done) {
        bar.getStyleClass().remove("step-bar-done");
        if (done) {
            bar.getStyleClass().add("step-bar-done");
        }
    }

    /** Redraws the family and pet cards */
    private void refreshHousehold() {
        countLabel.setText(family.size() + (family.size() == 1 ? " person" : " people"));
        memberList.getChildren().clear();
        for (FamilyMember member : family) {
            String medical = member.getMedicalNote().isEmpty() ? "No known needs" : member.getMedicalNote();
            memberList.getChildren().add(card(member.getName() + " · " + member.getAge(), "Medical: " + medical,
                    !member.getMedicalNote().isEmpty(), () -> editMember(member)));
        }
        petList.getChildren().clear();
        for (Pet pet : pets) {
            petList.getChildren().add(card(pet.getName() + " · " + pet.getType(), pet.getType(), false,
                    () -> editPet(pet)));
        }
    }

    /** Puts a person back in the form so it can be changed */
    private void editMember(FamilyMember member) {
        family.remove(member);
        memberNameField.setText(member.getName());
        memberAgeField.setText(String.valueOf(member.getAge()));
        memberMedicalField.setText(member.getMedicalNote());
        refreshHousehold();
    }

    /** Puts a pet back in the form so it can be changed */
    private void editPet(Pet pet) {
        pets.remove(pet);
        petNameField.setText(pet.getName());
        petTypeBox.setValue(pet.getType());
        refreshHousehold();
    }

    private HBox card(String title, String detail, boolean alert, Runnable onEdit) {
        Label name = new Label(title);
        name.getStyleClass().add("member-name");
        Label info = new Label(detail);
        info.getStyleClass().add("member-detail");
        info.setWrapText(true);
        VBox text = new VBox(4, name, info);

        SVGPath pencil = new SVGPath();
        pencil.setContent(PENCIL);
        pencil.setFill(null);
        pencil.setStroke(javafx.scene.paint.Color.web("#0B3C5D"));
        pencil.setStrokeWidth(2);
        Button edit = new Button();
        edit.setGraphic(pencil);
        edit.getStyleClass().add("icon-button");
        edit.setAccessibleText("Edit " + title);
        edit.setOnAction(e -> onEdit.run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox card = new HBox(text, spacer, edit);
        card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        card.getStyleClass().add("member-card");
        if (alert) {
            card.getStyleClass().add("member-card-alert");
        }
        return card;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
