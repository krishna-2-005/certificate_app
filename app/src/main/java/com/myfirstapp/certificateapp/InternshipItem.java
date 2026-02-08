package com.myfirstapp.certificateapp;

public class InternshipItem {
    private final long id;
    private final String title;
    private final String organisation;
    private final String link;
    private final String endDate;
    private final String description;

    public InternshipItem(long id, String title, String organisation, String link, String endDate, String description) {
        this.id = id;
        this.title = title != null ? title : "";
        this.organisation = organisation != null ? organisation : "";
        this.link = link != null ? link : "";
        this.endDate = endDate != null ? endDate : "";
        this.description = description != null ? description : "";
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getOrganisation() {
        return organisation;
    }

    public String getLink() {
        return link;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getDescription() {
        return description;
    }
}
