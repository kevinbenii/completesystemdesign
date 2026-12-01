package com.controllers;

import com.hurricane.model.Server;
import com.hurricane.model.Shelter;
import com.hurricane.model.User;
import com.location.Coordinates;
import com.location.DirectionStep;
import com.location.Directions;
import com.location.MapTools;
import com.sample.App;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.web.WebView;

// Turn-by-turn driving directions from the user to one shelter (prototype page 23)
public class DirectionsController {
    private static final String ICON_STRAIGHT = "M12 19V5 M5 12l7-7 7 7";
    private static final String ICON_LEFT = "M9 14L4 9l5-5 M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5V20";
    private static final String ICON_RIGHT = "M15 14l5-5-5-5 M20 9H9.5A5.5 5.5 0 0 0 4 14.5V20";
    private static final String ICON_FLAG = "M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z M4 22v-7";
    private static final double METERS_PER_MILE = 1609.344;

    // The shelter picked on the shelters screen
    private static Shelter shelter;

    @FXML
    private Label summaryLabel;
    @FXML
    private Label toLabel;
    @FXML
    private WebView webView;
    @FXML
    private VBox stepsBox;
    @FXML
    private HBox floodCard;
    @FXML
    private HBox nav;

    // Opens this screen for a shelter
    public static void open(Shelter picked) {
        shelter = picked;
        App.show("directions");
    }

    @FXML
    private void initialize() {
        UiHelper.fillNav(nav, "home");
        MapController.roundCorners(webView);
        User user = Server.getInstance().getCurrentUser();
        if (shelter == null || user == null || user.getLocation() == null) {
            summaryLabel.setText("No shelter picked");
            return;
        }
        toLabel.setText("To " + shelter.getName());

        // Only warn about flooding when there is a storm near the user
        boolean storm = UiHelper.findStorm(user) != null;
        floodCard.setVisible(storm);
        floodCard.setManaged(storm);

        // The map service is slow, so get the directions in the background
        Coordinates from = new Coordinates(user.getLocation().getLatitude(), user.getLocation().getLongitude());
        Coordinates to = new Coordinates(shelter.getLocation().getLatitude(), shelter.getLocation().getLongitude());
        Thread thread = new Thread(() -> {
            try {
                Directions directions = MapTools.getInstance().getDirections(from, to);
                Platform.runLater(() -> showDirections(directions, from, to));
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    summaryLabel.setText("Directions not available");
                    toLabel.setText("Check MAP_API_KEY and the internet connection.");
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void showDirections(Directions directions, Coordinates from, Coordinates to) {
        summaryLabel.setText(timeText(directions.getDurationSeconds()) + " · "
                + milesText(directions.getDistanceMeters()));

        for (DirectionStep step : directions.getSteps()) {
            Label text = new Label(step.getInstruction());
            text.setWrapText(true);
            text.getStyleClass().add("direction-text");
            HBox.setHgrow(text, Priority.ALWAYS);
            text.setMaxWidth(Double.MAX_VALUE);
            // The arrive step has no distance
            Label distance = new Label(step.getDistanceMeters() > 0 ? milesText(step.getDistanceMeters()) : "");
            distance.getStyleClass().add("member-detail");
            distance.setMinWidth(Label.USE_PREF_SIZE);
            HBox row = new HBox(14, stepIcon(step.getType()), text, distance);
            row.setAlignment(Pos.CENTER_LEFT);
            stepsBox.getChildren().add(row);
        }
        stepsBox.setVisible(true);
        stepsBox.setManaged(true);

        String places = "window.showPlaces(["
                + MapController.place(from.getLatitude(), from.getLongitude(), "you", "You", true) + ","
                + MapController.place(to.getLatitude(), to.getLongitude(), "best", shelter.getName(), true) + "]);";
        MapController.showMap(webView, places + MapController.routeScript(directions.getRoutePoints(), "#0B3C5D"));
    }

    private SVGPath stepIcon(int type) {
        switch (type) {
        case DirectionStep.LEFT:
        case DirectionStep.SHARP_LEFT:
        case DirectionStep.SLIGHT_LEFT:
        case DirectionStep.KEEP_LEFT:
        case DirectionStep.U_TURN:
            return UiHelper.icon(ICON_LEFT, "#0B3C5D");
        case DirectionStep.RIGHT:
        case DirectionStep.SHARP_RIGHT:
        case DirectionStep.SLIGHT_RIGHT:
        case DirectionStep.KEEP_RIGHT:
            return UiHelper.icon(ICON_RIGHT, "#0B3C5D");
        case DirectionStep.ARRIVE:
            return UiHelper.icon(ICON_FLAG, "#15803D");
        default:
            return UiHelper.icon(ICON_STRAIGHT, "#0B3C5D");
        }
    }

    // Like "18 min" or "1 hr 5 min"
    private String timeText(double seconds) {
        long minutes = Math.max(1, Math.round(seconds / 60));
        return minutes < 60 ? minutes + " min" : (minutes / 60) + " hr " + (minutes % 60) + " min";
    }

    // Like "1.1 mi", or "300 ft" for short steps
    private String milesText(double meters) {
        double miles = meters / METERS_PER_MILE;
        if (miles < 0.1) {
            long feet = Math.max(50, Math.round(miles * 5280 / 50) * 50);
            return feet + " ft";
        }
        return String.format("%.1f mi", miles);
    }

    @FXML
    private void handleBack() {
        App.show("shelters");
    }
}
