package com.location;

// One turn-by-turn step, like "Turn left onto Meeting St" for 1770 meters
public class DirectionStep {
    // Turn types from openrouteservice
    public static final int LEFT = 0;
    public static final int RIGHT = 1;
    public static final int SHARP_LEFT = 2;
    public static final int SHARP_RIGHT = 3;
    public static final int SLIGHT_LEFT = 4;
    public static final int SLIGHT_RIGHT = 5;
    public static final int U_TURN = 9;
    public static final int ARRIVE = 10;
    public static final int KEEP_LEFT = 12;
    public static final int KEEP_RIGHT = 13;

    private final String instruction;
    private final double distanceMeters;
    private final int type;

    public DirectionStep(String instruction, double distanceMeters, int type) {
        this.instruction = instruction;
        this.distanceMeters = distanceMeters;
        this.type = type;
    }

    public String getInstruction() {
        return instruction;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public int getType() {
        return type;
    }
}
