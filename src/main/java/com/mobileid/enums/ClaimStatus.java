package com.mobileid.enums;

public enum ClaimStatus {
    EN_ATTENTE("En attente"),
    EN_ATTENTE_N2("En attente N2"),
    A_REPONDRE_N1("A repondre N1"),
    EN_COURS("En cours"),
    RESOLU("Résolu"),
    ANOMALIES("Anomalies");

    private final String displayName;

    ClaimStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ClaimStatus fromDisplayName(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Statut invalide");
        }
        if ("RESOLUE".equalsIgnoreCase(value)) {
            return RESOLU;
        }
        for (ClaimStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Statut inconnu: " + value);
    }
}
