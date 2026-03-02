package com.mobileid.dto;

/**
 * DTO pour assigner une réclamation à un N2 (manager/responsable)
 */
public class AssignN2Request {
    private String claimId;         // ID de la réclamation
    private String n2Email;         // Email du N2 à assigner
    private String assignmentReason; // Raison de l'assignation (optionnel)
    private String priority;        // Priorité (HAUTE, MOYENNE, BASSE)

    public AssignN2Request() {}

    public AssignN2Request(String claimId, String n2Email) {
        this.claimId = claimId;
        this.n2Email = n2Email;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public String getN2Email() {
        return n2Email;
    }

    public void setN2Email(String n2Email) {
        this.n2Email = n2Email;
    }

    public String getAssignmentReason() {
        return assignmentReason;
    }

    public void setAssignmentReason(String assignmentReason) {
        this.assignmentReason = assignmentReason;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}
