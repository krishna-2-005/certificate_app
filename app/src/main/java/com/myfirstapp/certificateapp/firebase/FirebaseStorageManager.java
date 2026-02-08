package com.myfirstapp.certificateapp.firebase;

import android.net.Uri;
import com.google.android.gms.tasks.Task;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import java.util.UUID;

public class FirebaseStorageManager {
    private final FirebaseStorage storage;
    private static FirebaseStorageManager instance;

    private FirebaseStorageManager() {
        storage = FirebaseStorage.getInstance();
    }

    public static synchronized FirebaseStorageManager getInstance() {
        if (instance == null) {
            instance = new FirebaseStorageManager();
        }
        return instance;
    }

    public UploadTask uploadCertificate(Uri fileUri, String userId) {
        String certificateId = UUID.randomUUID().toString();
        StorageReference certificateRef = storage.getReference()
                .child("certificates")
                .child(userId)
                .child(certificateId + ".pdf");
        return certificateRef.putFile(fileUri);
    }

    public UploadTask uploadProfilePicture(Uri imageUri, String userId) {
        StorageReference profileRef = storage.getReference()
                .child("profile_pictures")
                .child(userId + ".jpg");
        return profileRef.putFile(imageUri);
    }

    public Task<Uri> getCertificateDownloadUrl(String certificatePath) {
        return storage.getReference().child(certificatePath).getDownloadUrl();
    }

    public Task<Void> deleteCertificate(String certificatePath) {
        return storage.getReference().child(certificatePath).delete();
    }

    public StorageReference getCertificateReference(String userId, String certificateId) {
        return storage.getReference()
                .child("certificates")
                .child(userId)
                .child(certificateId + ".pdf");
    }
}