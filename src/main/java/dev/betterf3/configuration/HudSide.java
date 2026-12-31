package dev.betterf3.configuration;

public enum HudSide {
    LEFT,
    RIGHT;

    public HudSide opposite() {
        return this == LEFT ? RIGHT : LEFT;
    }
}
