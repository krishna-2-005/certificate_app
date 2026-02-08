package com.myfirstapp.certificateapp.firebase;

import android.content.Context;
import android.net.Uri;
import androidx.annotation.NonNull;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;
    private final FirebaseStorage storage;
    
    private static FirebaseHelper instance;
    
    private FirebaseHelper() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
    }
    
    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    // Certificate Methods
    public Task<Void> createCertificate(CertificateModel certificate) {
        return db.collection("certificates")
                .document(certificate.getCertificateId())
                .set(certificate);
    }

    public Task<Void> updateCertificateStatus(String certificateId, String status) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        return db.collection("certificates")
                .document(certificateId)
                .update(updates);
    }

    // Storage Methods
    public UploadTask uploadCertificateFile(String certificateId, Uri fileUri) {
        StorageReference storageRef = storage.getReference()
                .child("certificates")
                .child(certificateId)
                .child("certificate.pdf");
        return storageRef.putFile(fileUri);
    }

    // User Methods
    public Task<Void> createUserProfile(UserModel user) {
        return db.collection("users")
                .document(user.getUserId())
                .set(user);
    }

    public Task<Void> updateUserProfile(String userId, Map<String, Object> updates) {
        return db.collection("users")
                .document(userId)
                .update(updates);
    }

    // Admin Methods
    public Task<Void> updateAdminSettings(Map<String, Object> settings) {
        return db.collection("admin")
                .document("settings")
                .set(settings);
    }
}