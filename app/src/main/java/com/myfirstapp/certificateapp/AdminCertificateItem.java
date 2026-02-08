package com.myfirstapp.certificateapp;

public class AdminCertificateItem {
    private final Certificate certificate;
    private final String studentName;
    private final String studentUserId;

    public AdminCertificateItem(Certificate certificate, String studentName, String studentUserId) {
        this.certificate = certificate;
        this.studentName = studentName != null ? studentName : "";
        this.studentUserId = studentUserId != null ? studentUserId : "";
    }

    public Certificate getCertificate() {
        return certificate;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentUserId() {
        return studentUserId;
    }
}
