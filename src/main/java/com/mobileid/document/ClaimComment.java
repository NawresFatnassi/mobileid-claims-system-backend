package com.mobileid.document;

import com.mobileid.enums.CommentType;

import java.time.LocalDateTime;

public class ClaimComment {
    private String id;
    private String claimId;
    private String author;
    private String authorRole;
    private String message;
    private LocalDateTime timestamp;
    private CommentType type;

    public ClaimComment() {
        this.timestamp = LocalDateTime.now();
    }

    public ClaimComment(String id, String claimId, String author, String authorRole, String message, LocalDateTime timestamp, CommentType type) {
        this.id = id;
        this.claimId = claimId;
        this.author = author;
        this.authorRole = authorRole;
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
    }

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

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthorRole() {
        return authorRole;
    }

    public void setAuthorRole(String authorRole) {
        this.authorRole = authorRole;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public CommentType getType() {
        return type;
    }

    public void setType(CommentType type) {
        this.type = type;
    }
}
