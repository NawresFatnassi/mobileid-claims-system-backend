package com.mobileid.dto;

public class ClaimRequest {
    private String citizen;
    private String email;
    private String category;
    private String level;
    private String priority;
    private String description;
    private String phone;
    private String cin;
    private Integer iaConfidence;
    private String iaSuggestedLevel;
    private String assignedTo;
    private String assignedDeveloper;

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
}
