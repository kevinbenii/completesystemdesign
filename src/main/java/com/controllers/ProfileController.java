package com.controllers;

import com.hurricane.model.FamilyMember;
import com.hurricane.model.Pet;
import com.hurricane.model.Server;
import com.hurricane.model.User;
import com.hurricane.model.Victim;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controls the profile screen: account details, household and log out.
 */
public class ProfileController {
    @FXML
    private Label nameLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private Label addressLabel;
    @FXML
    private VBox householdList;
    @FXML
    private HBox nav;

    @FXML
    private void initialize() {
        UiHelper.fillNav(nav, "profile");
        User user = Server.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        nameLabel.setText(user.getUsername());
        phoneLabel.setText(user.getPhoneNumber());
        if (user.getLocation() != null) {
            addressLabel.setText(user.getLocation().getFullAddress());
        }
        if (user instanceof Victim) {
            Victim victim = (Victim) user;
            for (FamilyMember member : victim.getFamilyMembers()) {
                String medical = member.getMedicalNote().isEmpty() ? "No known needs" : member.getMedicalNote();
                householdList.getChildren().add(line(member.getName() + " · " + member.getAge(),
                        "Medical: " + medical));
            }
            for (Pet pet : victim.getPets()) {
                householdList.getChildren().add(line(pet.getName() + " · " + pet.getType(), "Pet"));
            }
        }
        if (householdList.getChildren().isEmpty()) {
            householdList.getChildren().add(line("No household added", "You can add people when you create an account."));
        }
    }

    /** Logs out and returns to log in */
    @FXML
    private void handleLogout() {
        Server.getInstance().logout();
        App.show("login");
    }

    private VBox line(String title, String detail) {
        Label name = new Label(title);
        name.getStyleClass().add("member-name");
        Label info = new Label(detail);
        info.getStyleClass().add("member-detail");
        info.setWrapText(true);
        VBox box = new VBox(4, name, info);
        box.getStyleClass().add("member-card");
        return box;
    }
}
