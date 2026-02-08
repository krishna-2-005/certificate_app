package com.myfirstapp.certificateapp;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.myfirstapp.certificateapp.databinding.ActivityEditProfileBinding;

public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private DatabaseHelper dbHelper;
    private UserSessionManager sessionManager;
    private long accountId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new UserSessionManager(this);
        accountId = sessionManager.getAccountId();
        if (accountId == -1) {
            accountId = dbHelper.getDefaultAccountIdForRole("STUDENT");
        }

        // Set up gender dropdown
        setupGenderDropdown();

        // Load existing user data from database
        loadUserData();

        // Save button listener
        binding.btnUpdateProfile.setOnClickListener(v -> saveUserData());
    }

    /**
     * Sets up the gender dropdown using an array resource.
     */
    private void setupGenderDropdown() {
        // 👇 This line loads the gender array from res/values/arrays.xml
        String[] genders = getResources().getStringArray(R.array.gender_array);

        // Create an adapter for the dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                genders
        );
        binding.actvGender.setAdapter(adapter);
    }

    /**
     * Loads user data from the database and populates the form.
     */
    private void loadUserData() {
        try (Cursor cursor = dbHelper.getUser(accountId)) {
            if (cursor != null && cursor.moveToFirst()) {
                binding.etSapId.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_SAP_ID));
                binding.etFullName.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_FULL_NAME));
                binding.etEmail.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_EMAIL));
                binding.etMobile.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_MOBILE));
                binding.etLinkedIn.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_LINKEDIN));
                binding.etBatchYear.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_BATCH_YEAR));
                binding.etBranch.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_BRANCH));
                binding.etSpecialization.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_SPECIALIZATION));
                binding.etAicteId.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_AICTE_ID));
                binding.etCgpa.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_CGPA));
                binding.etBacklogs.setText(getStringFromCursor(cursor, DatabaseHelper.KEY_USER_BACKLOGS));

                String gender = getStringFromCursor(cursor, DatabaseHelper.KEY_USER_GENDER);
                if (gender != null && !gender.isEmpty()) {
                    binding.actvGender.setText(gender, false);
                }
            } else {
                clearFormFields();
            }
        }
    }

    private void clearFormFields() {
        binding.etSapId.setText("");
        binding.etFullName.setText("");
        binding.etEmail.setText("");
        binding.etMobile.setText("");
        binding.etLinkedIn.setText("");
        binding.etBatchYear.setText("");
        binding.etBranch.setText("");
        binding.etSpecialization.setText("");
        binding.etAicteId.setText("");
        binding.etCgpa.setText("");
        binding.etBacklogs.setText("");
        binding.actvGender.setText("", false);
    }

    /**
     * Safely retrieves a string value from the cursor using the column name.
     */
    private String getStringFromCursor(Cursor cursor, String columnName) {
        int colIndex = cursor.getColumnIndex(columnName);
        if (colIndex != -1) {
            return cursor.getString(colIndex);
        }
        return "";
    }

    /**
     * Saves the user data to the database.
     */
    private void saveUserData() {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_USER_SAP_ID, binding.etSapId.getText().toString());
        values.put(DatabaseHelper.KEY_USER_FULL_NAME, binding.etFullName.getText().toString());
        values.put(DatabaseHelper.KEY_USER_EMAIL, binding.etEmail.getText().toString());
        values.put(DatabaseHelper.KEY_USER_MOBILE, binding.etMobile.getText().toString());
        values.put(DatabaseHelper.KEY_USER_GENDER, binding.actvGender.getText().toString());
        values.put(DatabaseHelper.KEY_USER_LINKEDIN, binding.etLinkedIn.getText().toString());
        values.put(DatabaseHelper.KEY_USER_BATCH_YEAR, binding.etBatchYear.getText().toString());
        values.put(DatabaseHelper.KEY_USER_BRANCH, binding.etBranch.getText().toString());
        values.put(DatabaseHelper.KEY_USER_SPECIALIZATION, binding.etSpecialization.getText().toString());
        values.put(DatabaseHelper.KEY_USER_AICTE_ID, binding.etAicteId.getText().toString());
        values.put(DatabaseHelper.KEY_USER_CGPA, binding.etCgpa.getText().toString());
        values.put(DatabaseHelper.KEY_USER_BACKLOGS, binding.etBacklogs.getText().toString());

    dbHelper.addOrUpdateUser(accountId, values);

        Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}
