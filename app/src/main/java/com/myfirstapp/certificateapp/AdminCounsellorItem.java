package com.myfirstapp.certificateapp;

public class AdminCounsellorItem {
    private final long id;
    private final String name;
    private final String email;
    private final String certifications;
    private final String assignedUsers;

    public AdminCounsellorItem(long id, String name, String email, String certifications, String assignedUsers) {
        this.id = id;
        this.name = name != null ? name : "";
        this.email = email != null ? email : "";
        this.certifications = certifications != null ? certifications : "";
        this.assignedUsers = assignedUsers != null ? assignedUsers : "";
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCertifications() {
        return certifications;
    }

    public String getAssignedUsers() {
        return assignedUsers;
    }
}
