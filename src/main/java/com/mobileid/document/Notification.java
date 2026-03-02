package com.mobileid.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Document(collection = "notifications")
public class Notification {
    @Id
    private String id;
    private String claimId;
    private String claimCategory;
    private String senderName;
    private String senderRole;
    private String operatorEmail;
    private String resolution;
    private String kind;
    private Date timestamp;
    private boolean isRead;
    private boolean transferredToCitizen;
    private Date transferredAt;

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getClaimId() { return claimId; }
    public void setClaimId(String claimId) { this.claimId = claimId; }
    public String getClaimCategory() { return claimCategory; }
    public void setClaimCategory(String claimCategory) { this.claimCategory = claimCategory; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getSenderRole() { return senderRole; }
    public void setSenderRole(String senderRole) { this.senderRole = senderRole; }
    public String getOperatorEmail() { return operatorEmail; }
    public void setOperatorEmail(String operatorEmail) { this.operatorEmail = operatorEmail; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public boolean isTransferredToCitizen() { return transferredToCitizen; }
    public void setTransferredToCitizen(boolean transferredToCitizen) { this.transferredToCitizen = transferredToCitizen; }
    public Date getTransferredAt() { return transferredAt; }
    public void setTransferredAt(Date transferredAt) { this.transferredAt = transferredAt; }
    private String recipientEmail;
    
    public String getRecipientEmail() {
        return recipientEmail;
    }
    

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }
}
