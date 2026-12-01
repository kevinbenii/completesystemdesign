package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.FamilyMember;
import com.hurricane.model.Pet;
import com.hurricane.model.ReliefRequest;
import com.hurricane.model.Server;
import com.hurricane.model.Shelter;
import com.hurricane.model.Skill;
import com.hurricane.model.User;
import com.hurricane.model.Victim;
import com.sample.App;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;

// Nearby shelters sorted for the household, as a list or on a map (prototype pages 21 and 22)
public class SheltersController {
    private static final double NEARBY_MILES = 50;
    private static final String ICON_BED = "M2 4v16 M2 8h18a2 2 0 0 1 2 2v10 M2 17h20 M6 8v9";

    @FXML
    private Label householdLabel;
    @FXML
    private ToggleButton listToggle;
    @FXML
    private ToggleButton mapToggle;
    @FXML
    private Label emptyLabel;
    @FXML
    private VBox listBox;
    @FXML
    private VBox mapBox;
    @FXML
    private WebView webView;
    @FXML
    private VBox featuredHolder;
    @FXML
    private HBox nav;

    private User user;
    // Not saved anywhere: just holds the household's people, pets and medical needs for Server.isSuitable
    private ReliefRequest household;
    private final ArrayList<Shelter> shelters = new ArrayList<>();
    private Shelter best;
    private boolean mapLoaded;

    @FXML
    private void initialize() {
        UiHelper.fillNav(nav, "home");
        MapController.roundCorners(webView);

        ToggleGroup views = new ToggleGroup();
        listToggle.setToggleGroup(views);
        mapToggle.setToggleGroup(views);
        listToggle.setSelected(true);
        views.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            // Clicking the selected button again should not leave neither selected
            if (newToggle == null) {
                oldToggle.setSelected(true);
            } else {
                showView(newToggle == mapToggle);
            }
        });

        user = Server.getInstance().getCurrentUser();
        if (user == null || user.getLocation() == null) {
            showEmpty();
            return;
        }
        household = householdRequest(user);
        householdLabel.setText("Sorted for " + householdText());
        findShelters();
        if (shelters.isEmpty()) {
            showEmpty();
            return;
        }
        for (Shelter shelter : shelters)
            listBox.getChildren().add(shelterCard(shelter));
    }

    // Shelters within NEARBY_MILES: ones that fit the household first, then closest first
    private void findShelters() {
        for (Shelter shelter : Server.getInstance().getAllShelters()) {
            if (milesTo(shelter) <= NEARBY_MILES)
                shelters.add(shelter);
        }
        shelters.sort((a, b) -> {
            boolean aFits = fits(a);
            boolean bFits = fits(b);
            if (aFits != bFits)
                return aFits ? -1 : 1;
            return Double.compare(milesTo(a), milesTo(b));
        });
        if (!shelters.isEmpty() && fits(shelters.get(0)))
            best = shelters.get(0);
    }

    private boolean fits(Shelter shelter) {
        return Server.getInstance().isSuitable(shelter, household);
    }

    private double milesTo(Shelter shelter) {
        return shelter.getLocation().distanceTo(user.getLocation());
    }

    private ReliefRequest householdRequest(User user) {
        ReliefRequest request = new ReliefRequest(user.getLocation(), "", "", new ArrayList<Skill>(), null);
        if (user instanceof Victim) {
            Victim victim = (Victim) user;
            request.setPeopleCount(Math.max(1, victim.getFamilyMembers().size()));
            for (Pet pet : victim.getPets())
                request.addPet(pet);
            String needs = medicalNeeds(victim);
            request.setMedical(!needs.isEmpty(), needs);
        }
        return request;
    }

    // Like "asthma": the start of each family member's medical note
    private String medicalNeeds(Victim victim) {
        ArrayList<String> needs = new ArrayList<>();
        for (FamilyMember member : victim.getFamilyMembers()) {
            String note = member.getMedicalNote();
            if (note != null && !note.isBlank())
                needs.add(note.split(";")[0].trim().toLowerCase());
        }
        return String.join(", ", needs);
    }

    // Like "3 people · 1 dog · asthma"
    private String householdText() {
        int people = household.getPeopleCount();
        String text = people + (people == 1 ? " person" : " people");
        ArrayList<Pet> pets = household.getPets();
        if (pets.size() == 1)
            text += " · 1 " + pets.get(0).getType().toLowerCase();
        else if (pets.size() > 1)
            text += " · " + pets.size() + " pets";
        if (household.needsMedical())
            text += " · " + household.getMedicalNote();
        return text;
    }

    private void showView(boolean map) {
        listBox.setVisible(!map);
        listBox.setManaged(!map);
        householdLabel.setVisible(!map);
        householdLabel.setManaged(!map);
        mapBox.setVisible(map && !shelters.isEmpty());
        mapBox.setManaged(map && !shelters.isEmpty());
        // Only load the map the first time it is shown
        if (map && !mapLoaded && !shelters.isEmpty()) {
            mapLoaded = true;
            featuredHolder.getChildren().add(shelterCard(featured()));
            MapController.showMap(webView, placesScript());
        }
    }

    private void showEmpty() {
        emptyLabel.setVisible(true);
        emptyLabel.setManaged(true);
    }

    // The best match, or the closest shelter if none fits the household
    private Shelter featured() {
        return best != null ? best : shelters.get(0);
    }

    // You as a dot, the featured shelter as a labelled green pin, the rest as navy pins
    private String placesScript() {
        StringBuilder places = new StringBuilder(MapController.place(user.getLocation().getLatitude(),
                user.getLocation().getLongitude(), "you", "You", true));
        for (Shelter shelter : shelters) {
            boolean featured = shelter == featured();
            String label = featured
                    ? shelter.getLocation().getCity() + " · " + miles(shelter)
                    : shelter.getName();
            places.append(",").append(MapController.place(shelter.getLocation().getLatitude(),
                    shelter.getLocation().getLongitude(), featured ? "best" : "shelter", label, featured));
        }
        return "window.showPlaces([" + places + "]);";
    }

    private String miles(Shelter shelter) {
        return String.format("%.1f mi", milesTo(shelter));
    }

    // One shelter card: green edge for the best match, navy if it fits, orange if it does not
    private HBox shelterCard(Shelter shelter) {
        VBox body = new VBox(8);
        if (shelter == best) {
            Label bestLabel = new Label("Best match for your household");
            bestLabel.getStyleClass().add("shelter-best");
            body.getChildren().add(bestLabel);
        }

        Label name = new Label(shelter.getName());
        name.setWrapText(true);
        name.getStyleClass().add("request-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox titleRow = new HBox(8, name, spacer, UiHelper.icon(UiHelper.ICON_CHEVRON, "#0B3C5D"));
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label where = new Label(miles(shelter) + " · " + shelter.getLocation().getAddress() + ", "
                + shelter.getLocation().getCity());
        where.setWrapText(true);
        where.getStyleClass().add("member-detail");

        Label beds = new Label(shelter.getAvailableSpace() + " of " + shelter.getCapacity() + " beds open",
                UiHelper.icon(ICON_BED, "#5B6B7A"));
        beds.setGraphicTextGap(10);
        beds.getStyleClass().add("card-text");

        HBox chips = new HBox(8);
        if (!shelter.isOpen())
            chips.getChildren().add(chip("Closed", "bad"));
        if (shelter.acceptsDogs())
            chips.getChildren().add(chip("Dogs allowed", "good"));
        else
            chips.getChildren().add(chip(shelter.getPetCapacity() > 0 ? "No dogs" : "No pets", "bad"));
        chips.getChildren().add(shelter.hasMedicalStaff() ? chip("Medical staff", "info")
                : chip("No medical staff", "warn"));

        body.getChildren().addAll(titleRow, where, beds, chips);
        HBox.setHgrow(body, Priority.ALWAYS);
        HBox card = new HBox(body);
        String edge = shelter == best ? "complete" : fits(shelter) ? "active" : "open";
        card.getStyleClass().addAll("request-card", "request-card-" + edge);
        card.setOnMouseClicked(event -> DirectionsController.open(shelter));
        return card;
    }

    private Label chip(String text, String kind) {
        Label chip = new Label(text);
        chip.getStyleClass().addAll("shelter-chip", "shelter-chip-" + kind);
        return chip;
    }

    @FXML
    private void handleDirections() {
        DirectionsController.open(featured());
    }

    @FXML
    private void handleBack() {
        App.show("home");
    }
}
