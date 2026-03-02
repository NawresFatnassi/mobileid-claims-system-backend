package com.mobileid.document;

import com.mobileid.enums.ClaimCategory;
import com.mobileid.enums.ClaimLevel;
import com.mobileid.enums.ClaimStatus;
import com.mobileid.enums.Priority;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "claims")
public class Claim {
    @Id
    private String id;
    private String citizen;
    private String email;
    private ClaimCategory category;
    private ClaimLevel level;
    private Priority priority;
    private ClaimStatus status;
    private String description;

    private String assignedTo;
    private String assignedDeveloper;
    private List<String> assignedAdmins; // Administrateurs assignés à la réclamation
    private String operatorEmail; // Email de l'opérateur qui a créé la réclamation
    private boolean isRead = false; // Pour tracker si la réclamation a été lue

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    private String phone;
    private String cin;
    private Integer iaConfidence;
    private String iaSuggestedLevel;

    private List<ClaimComment> comments;
    private String resolution;

    public Claim() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.comments = new ArrayList<>();
        this.status = ClaimStatus.EN_ATTENTE;
    }

    public long getDate() {
        if (createdAt == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(createdAt, LocalDateTime.now());
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
        if (status == ClaimStatus.RESOLU) {
            this.resolvedAt = LocalDateTime.now();
        }
    }

    public void addComment(ClaimComment comment) {
        if (comments == null) {
            comments = new ArrayList<>();
        }
        comments.add(comment);
        updatedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCitizen() {
        return citizen;
    }

    public void setCitizen(String citizen) {
        this.citizen = citizen;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ClaimCategory getCategory() {
        return category;
    }

    public void setCategory(ClaimCategory category) {
        this.category = category;
    }

    public ClaimLevel getLevel() {
        return level;
    }

    public void setLevel(ClaimLevel level) {
        this.level = level;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getAssignedDeveloper() {
        return assignedDeveloper;
    }

    public void setAssignedDeveloper(String assignedDeveloper) {
        this.assignedDeveloper = assignedDeveloper;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public Integer getIaConfidence() {
        return iaConfidence;
    }

    public void setIaConfidence(Integer iaConfidence) {
        this.iaConfidence = iaConfidence;
    }

    public String getIaSuggestedLevel() {
        return iaSuggestedLevel;
    }

    public void setIaSuggestedLevel(String iaSuggestedLevel) {
        this.iaSuggestedLevel = iaSuggestedLevel;
    }

    public List<ClaimComment> getComments() {
        return comments;
    }

    public void setComments(List<ClaimComment> comments) {
        this.comments = comments;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public List<String> getAssignedAdmins() {
        return assignedAdmins;
    }

    public void setAssignedAdmins(List<String> assignedAdmins) {
        this.assignedAdmins = assignedAdmins;
    }

    public String getOperatorEmail() {
        return operatorEmail;
    }

    public void setOperatorEmail(String operatorEmail) {
        this.operatorEmail = operatorEmail;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
        this.updatedAt = LocalDateTime.now();
    }
}
