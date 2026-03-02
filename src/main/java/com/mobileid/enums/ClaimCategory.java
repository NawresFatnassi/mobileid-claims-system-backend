package com.mobileid.enums;

public enum ClaimCategory {
    PIN_NON_RECU("PIN non reçu"),
    TELEPHONE_INVALIDE("Téléphone invalide"),
    INFORMATIONS_ERRONEES("Informations erronées"),
    COMPTE_BLOQUE("Compte bloqué"),
    PROBLEME_TECHNIQUE("Problème technique");

    private final String displayName;

    ClaimCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ClaimCategory fromDisplayName(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Catégorie invalide");
        }
        for (ClaimCategory category : values()) {
            if (category.displayName.equalsIgnoreCase(value) || category.name().equalsIgnoreCase(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Catégorie inconnue: " + value);
    }
}
