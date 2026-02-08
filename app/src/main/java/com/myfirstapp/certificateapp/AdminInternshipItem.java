package com.myfirstapp.certificateapp;

public class AdminInternshipItem {
    private final long id;
    private final String title;
    private final String organization;
    private final String endDate;
    private final String description;

    public AdminInternshipItem(long id, String title, String organization, String endDate, String description) {
        this.id = id;
        this.title = title != null ? title : "";
        this.organization = organization != null ? organization : "";
        this.endDate = endDate != null ? endDate : "";
        this.description = description != null ? description : "";
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getOrganization() {
        return organization;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getDescription() {
        return description;
    }
}
