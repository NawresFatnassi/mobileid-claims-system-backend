package com.mobileid.dto;

/**
 * DTO pour une réponse aux citoyens (N2/Manager répond à un citoyen)
 */
public class ReplyRequest {
    private String claimId;      // ID de la réclamation
    private String response;     // Réponse du N2
    private String resolutionDraft;  // Brouillon de résolution (optionnel)
    private String status;       // Nouveau statut après réponse

    public ReplyRequest() {}

    public ReplyRequest(String claimId, String response) {
        this.claimId = claimId;
        this.response = response;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getResolutionDraft() {
        return resolutionDraft;
    }

    public void setResolutionDraft(String resolutionDraft) {
        this.resolutionDraft = resolutionDraft;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
