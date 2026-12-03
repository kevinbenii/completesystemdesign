package com.controllers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.function.Predicate;

import com.hurricane.model.*;
import com.sample.App;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

/**
 * Small pieces the screens share: icons, the bottom navigation bar,
 * finding the storm for a user and plain-words text for the data.
 */
public final class UiHelper {
    public static final String ICON_HOME = "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8 M3 10a2 2 0 0 1 .709-1.528l7-5.999a2 2 0 0 1 2.582 0l7 5.999A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z";
    public static final String ICON_HELP = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3 M12 17h.01";
    public static final String ICON_LIST = "M8 2h8v4H8z M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2 M12 11h4 M12 16h4 M8 11h.01 M8 16h.01";
    public static final String ICON_USER = "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2 M12 3a4 4 0 1 0 0 8 4 4 0 0 0 0-8z";
    public static final String ICON_CHEVRON = "M9 18l6-6-6-6";
    public static final String ICON_CLOCK = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z M12 6v6l4 2";
    public static final String ICON_CHECK = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z M9 12l2 2 4-4";
    public static final String ICON_TICK = "M20 6L9 17l-5-5";
    public static final String ICON_CIRCLE = "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z";

    private UiHelper() {
    }

    /** Outline icon from an SVG path */
    public static SVGPath icon(String path, String color) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setFill(null);
        icon.setStroke(Color.web(color));
        icon.setStrokeWidth(2);
        icon.setStrokeLineCap(StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(StrokeLineJoin.ROUND);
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

    /** Like "3 people · 1 dog" */
    public static String householdText(ReliefRequest request) {
        int people = Math.max(1, request.getPeopleCount());
        String text = people + (people == 1 ? " person" : " people");
        if (!request.getPets().isEmpty()) {
            int count = request.getPets().size();
            text += " · " + count + " " + (count == 1 ? request.getPets().get(0).getType().toLowerCase() : "pets");
        }
        return text;
    }

    /** Like "12 min ago", or empty if the request has no submit time */
    public static String timeAgo(ReliefRequest request) {
        if (request.getCreatedAt() == null) {
            return "";
        }
        long minutes = Duration.between(request.getCreatedAt(), LocalDateTime.now()).toMinutes();
        if (minutes < 1) {
            return "just now";
        }
        if (minutes < 60) {
            return minutes + " min ago";
        }
        return minutes < 1440 ? minutes / 60 + " h ago" : minutes / 1440 + " days ago";
    }

    /** Name of the household that sent the request */
    public static String requesterName(ReliefRequest request) {
        return request.getRequester() == null ? "Household" : request.getRequester().getUsername();
    }

    /** Shows the household's phone number (this app cannot place calls) */
    public static void showCall(ReliefRequest request) {
        if (request.getRequester() == null) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Call " + requesterName(request) + " at "
                + request.getRequester().getPhoneNumber());
        alert.setHeaderText(null);
        alert.showAndWait();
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
        item.setContentDisplay(ContentDisplay.TOP);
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

    /** Card that ticks off each password rule as the user types */
    public static VBox passwordRequirements(PasswordField field, PasswordField confirm) {
        Label heading = new Label("Password requirements");
        heading.getStyleClass().add("rules-heading");
        VBox card = new VBox(8, heading);
        card.getStyleClass().add("rules-card");
        addRule(card, field, "At least 12 characters", PasswordRules::hasLength);
        addRule(card, field, "An uppercase letter", PasswordRules::hasUppercase);
        addRule(card, field, "A lowercase letter", PasswordRules::hasLowercase);
        addRule(card, field, "A number", PasswordRules::hasNumber);
        addRule(card, field, "A special character", PasswordRules::hasSpecial);
        addMatchRule(card, field, confirm);
        return card;
    }

    /** Adds one rule line that updates when the password changes */
    private static void addRule(VBox card, PasswordField field, String text, Predicate<String> rule) {
        Label line = ruleLine(text);
        showRule(line, text, rule.test(field.getText()));
        field.textProperty().addListener((obs, old, now) -> showRule(line, text, rule.test(now)));
        card.getChildren().add(line);
    }

    /** Adds the line that checks both password boxes match */
    private static void addMatchRule(VBox card, PasswordField field, PasswordField confirm) {
        String text = "Both passwords match";
        Label line = ruleLine(text);
        Runnable update = () -> showRule(line, text, PasswordRules.matches(field.getText(), confirm.getText()));
        update.run();
        field.textProperty().addListener((obs, old, now) -> update.run());
        confirm.textProperty().addListener((obs, old, now) -> update.run());
        card.getChildren().add(line);
    }

    /** Makes an empty rule line */
    private static Label ruleLine(String text) {
        Label line = new Label(text);
        line.setGraphicTextGap(10);
        line.getStyleClass().add("rule-text");
        return line;
    }

    /** Shows a green tick when the rule is met, an empty circle when not */
    private static void showRule(Label line, String text, boolean met) {
        line.setGraphic(icon(met ? ICON_TICK : ICON_CIRCLE, met ? "#86EFAC" : "#D6E4F0"));
        line.setAccessibleText(text + (met ? ", done" : ", not done"));
        line.getStyleClass().remove("rule-met");
        if (met) {
            line.getStyleClass().add("rule-met");
        }
    }
}
