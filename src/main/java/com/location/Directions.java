package com.location;

import java.util.ArrayList;

// A whole trip: how far, how long, each step, and the points to draw on the map
public class Directions {
    private final double distanceMeters;
    private final double durationSeconds;
    private final ArrayList<DirectionStep> steps;
    private final ArrayList<Coordinates> routePoints;

    public Directions(double distanceMeters, double durationSeconds, ArrayList<DirectionStep> steps,
            ArrayList<Coordinates> routePoints) {
        this.distanceMeters = distanceMeters;
        this.durationSeconds = durationSeconds;
        this.steps = steps;
        this.routePoints = routePoints;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public double getDurationSeconds() {
        return durationSeconds;
    }

    public ArrayList<DirectionStep> getSteps() {
        return steps;
    }

    public ArrayList<Coordinates> getRoutePoints() {
        return routePoints;
    }
}
