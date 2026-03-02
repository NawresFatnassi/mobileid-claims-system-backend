package com.mobileid.dto;

/**
 * DTO pour recevoir les données d'une réclamation depuis un email externe
 * Contient les informations minimales requises du citoyen
 */
public class EmailClaimRequest {
    private String nom;          // Nom du citoyen
    private String prenom;       // Prénom du citoyen
    private String email;        // Email du citoyen
    private String cin;          // CIN du citoyen
    private String fromEmail;    // Email externe d'où provient la réclamation

    public EmailClaimRequest() {}

    public EmailClaimRequest(String nom, String prenom, String email, String cin, String fromEmail) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.cin = cin;
        this.fromEmail = fromEmail;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getFromEmail() {
        return fromEmail;
    }

    public void setFromEmail(String fromEmail) {
        this.fromEmail = fromEmail;
    }

    @Override
    public String toString() {
        return "EmailClaimRequest{" +
                "nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", cin='" + cin + '\'' +
                ", fromEmail='" + fromEmail + '\'' +
                '}';
    }
}
