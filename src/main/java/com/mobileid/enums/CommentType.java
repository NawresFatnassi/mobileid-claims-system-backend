package com.mobileid.enums;

public enum CommentType {
    INTERNAL("INTERNAL"),
    CITIZEN_REPLY("CITIZEN_REPLY"),
    DEVELOPER_RESPONSE("DEVELOPER_RESPONSE");

    private final String displayName;

    CommentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static CommentType fromDisplayName(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Type invalide");
        }
        for (CommentType type : values()) {
            if (type.displayName.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Type inconnu: " + value);
    }
}
