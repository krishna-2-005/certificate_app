package com.myfirstapp.certificateapp;

public class AdminStudentItem {
    private final long accountId;
    private final String fullName;
    private final String sapId;
    private final String email;
    private final String userId;

    public AdminStudentItem(long accountId, String fullName, String sapId, String email, String userId) {
        this.accountId = accountId;
        this.fullName = fullName != null ? fullName : "";
        this.sapId = sapId != null ? sapId : "";
        this.email = email != null ? email : "";
        this.userId = userId != null ? userId : "";
    }

    public long getAccountId() {
        return accountId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getSapId() {
        return sapId;
    }

    public String getEmail() {
        return email;
    }

    public String getUserId() {
        return userId;
    }
}
