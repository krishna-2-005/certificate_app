package com.myfirstapp.certificateapp;

public class Certificate {
    private int id;
    private String title;
    private String issuedBy;
    private String issueDate;
    private String certificateNumber;
    private String description;
    private String fileUri;
    private String fileName;
    private String fileMimeType;
    private long fileSizeBytes = -1L;
    private String category;
    private String status;
    private String createdAt;
    private long accountId;

    public Certificate() {
    }

    public Certificate(int id,
                       String title,
                       String issuedBy,
                       String issueDate,
                       String certificateNumber,
                       String description,
                       String fileUri,
                       String fileName,
                       String fileMimeType,
                       long fileSizeBytes,
                       String category,
                       String status,
                       String createdAt,
                       long accountId) {
        this.id = id;
        this.title = title;
        this.issuedBy = issuedBy;
        this.issueDate = issueDate;
        this.certificateNumber = certificateNumber;
        this.description = description;
        this.fileUri = fileUri;
        this.fileName = fileName;
        this.fileMimeType = fileMimeType;
        this.fileSizeBytes = fileSizeBytes;
        this.category = category;
        this.status = status;
        this.createdAt = createdAt;
        this.accountId = accountId;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(String issuedBy) {
        this.issuedBy = issuedBy;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFileUri() {
        return fileUri;
    }

    public void setFileUri(String fileUri) {
        this.fileUri = fileUri;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileMimeType() {
        return fileMimeType;
    }

    public void setFileMimeType(String fileMimeType) {
        this.fileMimeType = fileMimeType;
    }

    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public boolean hasAttachment() {
        return fileUri != null && !fileUri.isEmpty();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }
}
