package com.controllers;

import java.util.ArrayList;

import com.hurricane.model.Hurricane;
import com.hurricane.model.ReliefRequest;
import com.hurricane.model.Server;
import com.hurricane.model.Skill;
import com.hurricane.model.User;
import com.hurricane.model.Victim;
import com.sample.App;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Small pieces the screens share: icons, the bottom navigation bar,
 * the storm alert card and plain-words text for the data.
 */
public final class UiHelper {
    public static final String ICON_HOME = "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8 M3 10a2 2 0 0 1 .709-1.528l7-5.999a2 2 0 0 1 2.582 0l7 5.999A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z";
    public static final String ICON_HELP = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3 M12 17h.01";
    public static final String ICON_LIST = "M8 2h8v4H8z M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2 M12 11h4 M12 16h4 M8 11h.01 M8 16h.01";
    public static final String ICON_USER = "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2 M12 3a4 4 0 1 0 0 8 4 4 0 0 0 0-8z";
    public static final String ICON_CHEVRON = "M9 18l6-6-6-6";
    public static final String ICON_CLOCK = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z M12 6v6l4 2";
    public static final String ICON_CHECK = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z M9 12l2 2 4-4";

    private static final String[] SEVERITY = { "#A16207", "#B45309", "#C2410C", "#B91C1C", "#7F1D1D" };
    private static final String[] SEVERITY_WORD = { "Minor", "Moderate", "Major", "Severe", "Catastrophic" };

    private UiHelper() {
    }

    /** Outline icon from an SVG path */
    public static SVGPath icon(String path, String color) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setFill(null);
        icon.setStroke(Color.web(color));
        icon.setStrokeWidth(2);
        icon.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        return icon;
    }

    /** Plain words for a kind of help */
    public static String skillName(Skill skill) {
        if (skill == null) {
            return "Other";
        }
        String name = skill.name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    /** The kind of help a request is for */
    public static String requestType(ReliefRequest request) {
        ArrayList<Skill> skills = request.getRequiredSkills();
        return skills == null || skills.isEmpty() ? "Other" : skillName(skills.get(0));
    }

    /** Short code for a request, like #HR-2A4F */
    public static String requestCode(ReliefRequest request) {
        return "#HR-" + request.getId().toString().substring(0, 4).toUpperCase();
    }

    /** The hurricane that affects this user, or the nearest one within 500 miles */
    public static Hurricane findStorm(User user) {
        if (user == null) {
            return null;
        }
        if (user instanceof Victim && ((Victim) user).getAffectedByHurricane() != null) {
            return ((Victim) user).getAffectedByHurricane();
        }
        Hurricane nearest = null;
        for (Hurricane storm : Server.getInstance().filterHurricanesByLocation(user.getLocation(), 500)) {
            if (nearest == null || storm.getLocation().distanceTo(user.getLocation()) < nearest.getLocation()
                    .distanceTo(user.getLocation())) {
                nearest = storm;
            }
        }
        return nearest;
    }

    /** The orange storm alert card with a category badge and a five-step bar */
    public static VBox stormCard(Hurricane storm) {
        int category = storm.getCategory();
        String color = SEVERITY[category - 1];

        Label cat = new Label("CAT");
        cat.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label number = new Label(String.valueOf(category));
        number.setStyle("-fx-text-fill: white; -fx-font-size: 34px; -fx-font-weight: bold;");
        VBox badgeText = new VBox(-4, cat, number);
        badgeText.setAlignment(Pos.CENTER);
        StackPane badge = new StackPane(badgeText);
        badge.setMinSize(68, 68);
        badge.setMaxSize(68, 68);
        badge.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 14;");

        Label heading = new Label("Storm alert · " + SEVERITY_WORD[category - 1]);
        heading.setStyle("-fx-text-fill: #9A3412; -fx-font-size: 15px; -fx-font-weight: bold;");
        String place = storm.getLocation().getCity();
        Label name = new Label("Hurricane near " + place);
        name.setWrapText(true);
        name.setStyle("-fx-text-fill: #0B3C5D; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label wind = new Label(Math.round(storm.getWindSpeed()) + " mph winds");
        wind.getStyleClass().add("subtitle");
        VBox text = new VBox(0, heading, name, wind);
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox top = new HBox(14, badge, text);
        top.setAlignment(Pos.CENTER_LEFT);

        HBox bar = new HBox(8);
        for (int i = 0; i < 5; i++) {
            Region segment = new Region();
            segment.setPrefHeight(10);
            segment.setMinHeight(10);
            segment.setStyle("-fx-background-radius: 5; -fx-background-color: "
                    + (i < category ? SEVERITY[i] : "#DDE5EC") + ";");
            HBox.setHgrow(segment, Priority.ALWAYS);
            segment.setMaxWidth(Double.MAX_VALUE);
            bar.getChildren().add(segment);
        }

        VBox card = new VBox(14, top, bar);
        card.setStyle("-fx-background-color: #FFF4EA; -fx-border-color: #F2C9A5; -fx-border-radius: 16;"
                + "-fx-background-radius: 16; -fx-padding: 16;");
        return card;
    }

    /**
     * Fills the bottom navigation bar. Victims get Home, Help, Requests and
     * Profile; the active tab is highlighted.
     */
    public static void fillNav(HBox nav, String active) {
        nav.getChildren().clear();
        nav.getStyleClass().add("nav-bar");
        nav.getChildren().add(navItem("Home", ICON_HOME, "home", active, "home"));
        nav.getChildren().add(navItem("Help", ICON_HELP, "help", active, "create_request"));
        nav.getChildren().add(navItem("Requests", ICON_LIST, "requests", active, "home"));
        nav.getChildren().add(navItem("Profile", ICON_USER, "profile", active, "profile"));
    }

    private static Button navItem(String label, String iconPath, String key, String active, String screen) {
        boolean on = key.equals(active);
        String color = on ? "#0B3C5D" : "#5B6B7A";
        Button item = new Button(label, icon(iconPath, color));
        item.setContentDisplay(javafx.scene.control.ContentDisplay.TOP);
        item.setGraphicTextGap(4);
        item.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(item, Priority.ALWAYS);
        item.getStyleClass().add("nav-item");
        if (on) {
            item.getStyleClass().add("nav-item-active");
        }
        item.setOnAction(e -> App.show(screen));
        return item;
    }
}
