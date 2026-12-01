package com.controllers;

import com.sample.App;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

/**
 * The bottom navigation bar for volunteers (Home, Tasks, Profile).
 * Each screen includes volunteer_nav.fxml and calls setActive for its own tab.
 */
public class VolunteerNavController {
    @FXML
    private Button homeButton;
    @FXML
    private Button tasksButton;
    @FXML
    private Button profileButton;

    /** Highlights one tab: "home", "tasks" or "profile" */
    public void setActive(String tab) {
        Button active = tab.equals("home") ? homeButton : tab.equals("tasks") ? tasksButton : profileButton;
        active.getStyleClass().add("nav-item-active");
    }

    @FXML
    private void goHome() {
        App.show("volunteer_home");
    }

    @FXML
    private void goTasks() {
        App.show("volunteer_tasks");
    }

    @FXML
    private void goProfile() {
        App.show("volunteer_profile");
    }
}
