package com.myfirstapp.certificateapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;

import com.myfirstapp.certificateapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DatabaseHelper dbHelper;
    private UserSessionManager sessionManager;
    private long accountId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        
        setSupportActionBar(binding.toolbar);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new UserSessionManager(this);
        accountId = sessionManager.getAccountId();
        if (accountId == -1) {
            accountId = dbHelper.getDefaultAccountIdForRole("STUDENT");
        }

        binding.btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        binding.btnViewCertificates.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CertificatesListActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {
        // Always close the cursor to avoid leaking cursor windows and crashing the app.
        try (Cursor cursor = dbHelper.getUser(accountId)) {
            if (cursor != null && cursor.moveToFirst()) {
                int sapIdIndex = cursor.getColumnIndex(DatabaseHelper.KEY_USER_SAP_ID);
                int nameIndex = cursor.getColumnIndex(DatabaseHelper.KEY_USER_FULL_NAME);
                int emailIndex = cursor.getColumnIndex(DatabaseHelper.KEY_USER_EMAIL);
                int batchIndex = cursor.getColumnIndex(DatabaseHelper.KEY_USER_BATCH_YEAR);
                int branchIndex = cursor.getColumnIndex(DatabaseHelper.KEY_USER_BRANCH);

                if (sapIdIndex != -1) binding.tvUserId.setText(cursor.getString(sapIdIndex));
                if (nameIndex != -1) binding.tvUsername.setText(cursor.getString(nameIndex));
                if (emailIndex != -1) binding.tvEmail.setText(cursor.getString(emailIndex));
                if (batchIndex != -1) binding.tvBatchYear.setText(cursor.getString(batchIndex));
                if (branchIndex != -1) binding.tvBranch.setText(cursor.getString(branchIndex));
            } else {
                binding.tvUserId.setText("N/A");
                binding.tvUsername.setText("N/A");
                binding.tvEmail.setText("N/A");
                binding.tvBatchYear.setText("N/A");
                binding.tvBranch.setText("N/A");
                Toast.makeText(this, "No profile data. Please edit your profile.", Toast.LENGTH_LONG).show();
            }
        }
    }
}

