package com.myfirstapp.certificateapp.firebase;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class FirebaseAuthManager {
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;
    private static FirebaseAuthManager instance;

    private FirebaseAuthManager() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseAuthManager getInstance() {
        if (instance == null) {
            instance = new FirebaseAuthManager();
        }
        return instance;
    }

    public Task<AuthResult> signInWithEmailAndPassword(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password);
    }

    public Task<AuthResult> createUserWithEmailAndPassword(String email, String password) {
        return auth.createUserWithEmailAndPassword(email, password);
    }

    public Task<Void> resetPassword(String email) {
        return auth.sendPasswordResetEmail(email);
    }

    public void signOut() {
        auth.signOut();
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public Task<Void> createUserProfile(UserModel user) {
        return db.collection("users")
                .document(user.getUserId())
                .set(user);
    }

    public boolean isUserLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public Task<Void> updateUserRole(String userId, String role) {
        return db.collection("users")
                .document(userId)
                .update("role", role);
    }

    public Task<DocumentSnapshot> getUserProfile(String userId) {
        return db.collection("users")
                .document(userId)
                .get();
    }

    public Task<QuerySnapshot> getUserProfileByEmail(String email) {
        return db.collection("users")
                .whereEqualTo("email", email)
                .limit(1)
                .get();
    }
}