package com.mobileid.enums;

public enum ClaimLevel {
    LEVEL_1("LEVEL 1"),
    LEVEL_2("LEVEL 2"),
    LEVEL_3("LEVEL 3");

    private final String displayName;

    ClaimLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ClaimLevel fromDisplayName(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Niveau invalide");
        }
        for (ClaimLevel level : values()) {
            if (level.displayName.equalsIgnoreCase(value) || level.name().equalsIgnoreCase(value)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Niveau inconnu: " + value);
    }
}
