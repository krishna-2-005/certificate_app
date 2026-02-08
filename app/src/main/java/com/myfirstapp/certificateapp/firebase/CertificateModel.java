package com.myfirstapp.certificateapp.firebase;

import java.util.Date;
import java.util.Map;

public class CertificateModel {
    private String certificateId;
    private String userId;
    private String title;
    private String description;
    private String category;
    private String status;
    private String fileUrl;
    private Date createdAt;
    private Date updatedAt;
    private Map<String, Object> metadata;

    public CertificateModel() {
        // Required empty constructor for Firestore
    }

    public CertificateModel(String certificateId, String userId, String title, String description,
                           String category, String status, String fileUrl, Map<String, Object> metadata) {
        this.certificateId = certificateId;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = status;
        this.fileUrl = fileUrl;
        this.metadata = metadata;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Getters and Setters
    public String getCertificateId() { return certificateId; }
    public void setCertificateId(String certificateId) { this.certificateId = certificateId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) { 
        this.status = status;
        this.updatedAt = new Date();
    }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}