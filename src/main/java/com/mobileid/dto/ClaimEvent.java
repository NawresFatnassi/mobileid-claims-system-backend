package com.mobileid.dto;

public class ClaimEvent {
    private String type;
    private String claimId;
    private String status;
    private String assignedTo;
    private String operatorEmail;
    private String level;
    private String category;
    private String resolution;
    private String senderRole;
    private String senderEmail;
    private String timestamp;

    public ClaimEvent() {}

    public ClaimEvent(String type, String claimId, String status, String assignedTo,
                      String operatorEmail, String level, String category, String resolution,
                      String senderRole, String senderEmail, String timestamp) {
        this.type = type;
        this.claimId = claimId;
        this.status = status;
        this.assignedTo = assignedTo;
        this.operatorEmail = operatorEmail;
        this.level = level;
        this.category = category;
        this.resolution = resolution;
        this.senderRole = senderRole;
        this.senderEmail = senderEmail;
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getOperatorEmail() {
        return operatorEmail;
    }

    public void setOperatorEmail(String operatorEmail) {
        this.operatorEmail = operatorEmail;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(String senderRole) {
        this.senderRole = senderRole;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
