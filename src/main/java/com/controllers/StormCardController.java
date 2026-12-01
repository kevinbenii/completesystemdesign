package com.controllers;

import com.hurricane.model.Hurricane;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/**
 * The storm alert card shared by the victim and volunteer home screens.
 * The card is drawn in storm_card.fxml and stays hidden until show() is called.
 */
public class StormCardController {
    private static final String[] WORDS = { "Minor", "Moderate", "Major", "Severe", "Catastrophic" };

    @FXML
    private VBox card;
    @FXML
    private StackPane badge;
    @FXML
    private Label number;
    @FXML
    private Label heading;
    @FXML
    private Label name;
    @FXML
    private Label wind;
    @FXML
    private HBox bar;

    /** Shows the card for a storm: category color, words and the 5-step bar */
    public void show(Hurricane storm) {
        int category = storm.getCategory();
        badge.getStyleClass().add("cat-" + category);
        number.setText(String.valueOf(category));
        heading.setText("Storm alert · " + WORDS[category - 1]);
        // "Hurricane Delia" once the storm is named, "Hurricane near Charleston" before that
        name.setText(storm.getName().isBlank() ? "Hurricane near " + storm.getLocation().getCity()
                : "Hurricane " + storm.getName());
        wind.setText(Math.round(storm.getWindSpeed()) + " mph winds");
        // Color the first "category" segments; the rest stay grey
        for (int i = 0; i < category; i++) {
            bar.getChildren().get(i).getStyleClass().add("seg-" + (i + 1));
        }
        card.setVisible(true);
        card.setManaged(true);
    }
}
