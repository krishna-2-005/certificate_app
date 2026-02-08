package com.myfirstapp.certificateapp.firebase;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.Date;

public class FirebaseQueryManager {
    private final FirebaseFirestore db;
    private static FirebaseQueryManager instance;

    private FirebaseQueryManager() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseQueryManager getInstance() {
        if (instance == null) {
            instance = new FirebaseQueryManager();
        }
        return instance;
    }

    // Certificate Queries
    public Task<QuerySnapshot> getCertificatesByUser(String userId) {
        return db.collection("certificates")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get();
    }

    public Task<QuerySnapshot> getCertificatesByStatus(String status) {
        return db.collection("certificates")
                .whereEqualTo("status", status)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get();
    }

    public Task<QuerySnapshot> getCertificatesByCategory(String category) {
        return db.collection("certificates")
                .whereEqualTo("category", category)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get();
    }

    public Task<QuerySnapshot> getCertificatesByDateRange(Date startDate, Date endDate) {
        return db.collection("certificates")
                .whereGreaterThanOrEqualTo("createdAt", startDate)
                .whereLessThanOrEqualTo("createdAt", endDate)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get();
    }

    // User Queries
    public Task<QuerySnapshot> getUsersByRole(String role) {
        return db.collection("users")
                .whereEqualTo("role", role)
                .orderBy("name")
                .get();
    }

    public Task<QuerySnapshot> getActiveUsers() {
        return db.collection("users")
                .whereEqualTo("isActive", true)
                .orderBy("lastLoginAt", Query.Direction.DESCENDING)
                .get();
    }

    public Task<QuerySnapshot> getUsersByDepartment(String department) {
        return db.collection("users")
                .whereEqualTo("department", department)
                .orderBy("name")
                .get();
    }

    // Analytics Queries
    public Task<QuerySnapshot> getCertificateCountByStatus() {
        return db.collection("certificates")
                .get();
    }

    public Task<QuerySnapshot> getCertificateCountByCategory() {
        return db.collection("certificates")
                .get();
    }
}