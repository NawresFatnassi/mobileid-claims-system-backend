package com.mobileid.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * AuditLog - Enregistrement des actions sur les réclamations
 * Traçabilité complète pour conformité audit/support
 */
@Document(collection = "audit_logs")
public class AuditLog {
    @Id
    private String id;
    
    // Identifiants
    private String claimId;          // ID de la réclamation
    private String action;           // Action effectuée (CREATED, ASSIGNED, RESOLVED, REPLIED, READ)
    private String source;           // Source de l'action (EMAIL, USER, SYSTEM)
    
    // Utilisateur
    private String userId;           // Email de l'utilisateur ayant effectué l'action
    private String userRole;         // Rôle de l'utilisateur (OPERATOR, N2, DEVELOPER, ADMIN)
    
    // Détails
    private String description;      // Description de l'action
    private String previousValue;    // Ancienne valeur (pour les modify)
    private String newValue;         // Nouvelle valeur
    
    // Métadonnées
    private LocalDateTime timestamp; // Quand l'action a eu lieu
    private String ipAddress;        // IP de l'utilisateur
    private String userAgent;        // User-Agent du navigateur
    private long processingTimeMs;   // Temps de traitement en ms
    
    public AuditLog() {
        this.timestamp = LocalDateTime.now();
    }
    
    public AuditLog(String claimId, String action, String source, String userId, String description) {
        this();
        this.claimId = claimId;
        this.action = action;
        this.source = source;
        this.userId = userId;
        this.description = description;
    }

    // Getters & Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPreviousValue() {
        return previousValue;
    }

    public void setPreviousValue(String previousValue) {
        this.previousValue = previousValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public long getProcessingTimeMs() {
        return processingTimeMs;
    }

    public void setProcessingTimeMs(long processingTimeMs) {
        this.processingTimeMs = processingTimeMs;
    }
}
