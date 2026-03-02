package com.mobileid.enums;

public enum Priority {
    FAIBLE("Faible"),
    MOYENNE("Moyenne"),
    ELEVEE("Élevée"),
    URGENT("Urgent");

    private final String displayName;

    Priority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Priority fromDisplayName(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Priorité invalide");
        }
        for (Priority priority : values()) {
            if (priority.displayName.equalsIgnoreCase(value) || priority.name().equalsIgnoreCase(value)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Priorité inconnue: " + value);
    }
}
