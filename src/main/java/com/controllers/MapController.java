package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.ReliefRequest;
import com.hurricane.model.Server;
import com.hurricane.model.Shelter;
import com.location.Coordinates;
import com.location.DrivingRoute;
import com.location.MapTools;
import com.sample.App;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.shape.Rectangle;
import javafx.scene.web.WebView;
import javafx.util.Duration;

// Shows the driving route from the selected request to its shelter
public class MapController {
    @FXML
    private WebView webView;
    @FXML
    private Label closestShelterLabel;

    private DrivingRoute route;

    // Loads the map page into a WebView, then runs the script that draws on it.
    // The shelters and directions screens use this too.
    public static void showMap(WebView webView, String script) {
        ChangeListener<Worker.State> onLoaded = new ChangeListener<>() {
            @Override
            public void changed(ObservableValue<? extends Worker.State> observable, Worker.State oldState,
                    Worker.State newState) {
                if (newState == Worker.State.SUCCEEDED) {
                    observable.removeListener(this);
                    // Wait a moment for the page to size itself before drawing
                    PauseTransition pause = new PauseTransition(Duration.millis(250));
                    pause.setOnFinished(event -> webView.getEngine().executeScript(script));
                    pause.play();
                }
            }
        };
        webView.getEngine().getLoadWorker().stateProperty().addListener(onLoaded);
        webView.getEngine().load(App.class.getResource("/com/sample/map.html").toExternalForm());
    }

    // One place for window.showPlaces, like {latitude: 32.8, longitude: -79.9, kind: 'best', ...}
    public static String place(double latitude, double longitude, String kind, String label,
            boolean alwaysShowLabel) {
        return "{latitude: " + latitude + ", longitude: " + longitude + ", kind: '" + kind + "', label: "
                + javaScriptString(label) + ", alwaysShowLabel: " + alwaysShowLabel + "}";
    }

    // The script that draws a route line in a color
    public static String routeScript(ArrayList<Coordinates> routePoints, String color) {
        StringBuilder points = new StringBuilder();
        for (Coordinates point : routePoints) {
            if (points.length() > 0)
                points.append(",");
            points.append("[").append(point.getLatitude()).append(",").append(point.getLongitude()).append("]");
        }
        return "window.showRoute([" + points + "], '" + color + "');";
    }

    // Gives a map rounded corners like the cards
    public static void roundCorners(WebView webView) {
        Rectangle clip = new Rectangle();
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        clip.widthProperty().bind(webView.widthProperty());
        clip.heightProperty().bind(webView.heightProperty());
        webView.setClip(clip);
    }

    // Quotes text so it can go inside a script safely
    public static String javaScriptString(String text) {
        return "'" + text.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    @FXML
    private void initialize() {
        // The map service is slow, so look up the route in the background
        ReliefRequest request = App.getSelectedRequest();
        Thread thread = new Thread(() -> loadRoute(request));
        thread.setDaemon(true);
        thread.start();
    }

    private void loadRoute(ReliefRequest request) {
        try {
            Shelter shelter = closestSuitableShelter(request);
            if (shelter == null) {
                Platform.runLater(() -> closestShelterLabel.setText("No suitable shelter found."));
                return;
            }
            route = MapTools.getInstance().getDrivingRoute(request.getLocation().toAddress(),
                    shelter.getLocation().toAddress());
            Platform.runLater(() -> {
                closestShelterLabel.setText("Closest shelter: " + shelter.getName());
                showMap(webView, drawRouteScript());
            });
        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(() -> closestShelterLabel.setText("Could not load the map. Check MAP_API_KEY and the internet."));
        }
    }

    // Nearest suitable shelter in a straight line, so only one route has to be looked up online
    private Shelter closestSuitableShelter(ReliefRequest request) {
        Shelter closest = null;
        for (Shelter shelter : Server.getInstance().getAllShelters()) {
            if (!Server.getInstance().isSuitable(shelter, request))
                continue;
            if (closest == null || shelter.getLocation().distanceTo(request.getLocation())
                    < closest.getLocation().distanceTo(request.getLocation()))
                closest = shelter;
        }
        return closest;
    }

    // The map page's JavaScript to add the two pins and the route line
    private String drawRouteScript() {
        String start = route.getStartingLocation().getCoordinates().getLatitude() + ", longitude: "
                + route.getStartingLocation().getCoordinates().getLongitude();
        String end = route.getEndingLocation().getCoordinates().getLatitude() + ", longitude: "
                + route.getEndingLocation().getCoordinates().getLongitude();
        return "window.showLocations(["
                + "{latitude: " + start + ", address: 'Request'},"
                + "{latitude: " + end + ", address: 'Shelter'}]);"
                + routeScript(route.getRoutePoints(), "blue");
    }

    // Goes back to the request the map was opened from
    @FXML
    private void handleBack() {
        App.show("request_details");
    }
}
