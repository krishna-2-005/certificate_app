package com.myfirstapp.certificateapp;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.myfirstapp.certificateapp.databinding.FragmentStudentProfileBinding;

public class StudentProfileFragment extends Fragment {

    private FragmentStudentProfileBinding binding;
    private DatabaseHelper dbHelper;
    private UserSessionManager sessionManager;
    private long accountId = -1L;

    public static StudentProfileFragment newInstance() {
        return new StudentProfileFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new UserSessionManager(requireContext());
        accountId = sessionManager.getAccountId();
        if (accountId == -1) {
            accountId = dbHelper.getDefaultAccountIdForRole("STUDENT");
        }
        populateProfile();
        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());
        binding.btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void populateProfile() {
        if (accountId == -1) {
            return;
        }
        try (Cursor cursor = dbHelper.getUser(accountId)) {
            if (cursor != null && cursor.moveToFirst()) {
                binding.etSapId.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_SAP_ID));
                binding.etFullName.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_FULL_NAME));
                binding.etEmail.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_EMAIL));
                binding.etMobile.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_MOBILE));
                binding.etGender.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_GENDER));
                binding.etLinkedIn.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_LINKEDIN));
                binding.etBatchYear.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_BATCH_YEAR));
                binding.etBranch.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_BRANCH));
                binding.etSpecialization.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_SPECIALIZATION));
                binding.etAicteId.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_AICTE_ID));
                binding.etCgpa.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_CGPA));
                binding.etBacklogs.setText(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_BACKLOGS));
            }
        }
    }

    private void saveProfile() {
        if (accountId == -1) {
            Toast.makeText(requireContext(), "Unable to determine account", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_USER_SAP_ID, binding.etSapId.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_FULL_NAME, binding.etFullName.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_EMAIL, binding.etEmail.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_MOBILE, binding.etMobile.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_GENDER, binding.etGender.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_LINKEDIN, binding.etLinkedIn.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_BATCH_YEAR, binding.etBatchYear.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_BRANCH, binding.etBranch.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_SPECIALIZATION, binding.etSpecialization.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_AICTE_ID, binding.etAicteId.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_CGPA, binding.etCgpa.getText().toString().trim());
        values.put(DatabaseHelper.KEY_USER_BACKLOGS, binding.etBacklogs.getText().toString().trim());

        dbHelper.addOrUpdateUser(accountId, values);
        Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
    }

    private void changePassword() {
        if (accountId == -1) {
            Toast.makeText(requireContext(), "Unable to determine account", Toast.LENGTH_SHORT).show();
            return;
        }

        String current = binding.etCurrentPassword.getText().toString();
        String next = binding.etNewPassword.getText().toString();
        String confirm = binding.etConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(current)) {
            binding.etCurrentPassword.setError("Required");
            binding.etCurrentPassword.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(next)) {
            binding.etNewPassword.setError("Required");
            binding.etNewPassword.requestFocus();
            return;
        }
        if (next.length() < 6) {
            binding.etNewPassword.setError("Use at least 6 characters");
            binding.etNewPassword.requestFocus();
            return;
        }
        if (!TextUtils.equals(next, confirm)) {
            binding.etConfirmPassword.setError("Passwords do not match");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        String storedPassword = null;
        try (Cursor cursor = dbHelper.getAccountById(accountId)) {
            if (cursor != null && cursor.moveToFirst()) {
                storedPassword = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_ACCOUNT_PASSWORD);
            }
        }

        if (storedPassword == null || !storedPassword.equals(current)) {
            binding.etCurrentPassword.setError("Incorrect password");
            binding.etCurrentPassword.requestFocus();
            return;
        }

        int rows = dbHelper.updateAccountPassword(accountId, next);
        if (rows > 0) {
            Toast.makeText(requireContext(), "Password updated", Toast.LENGTH_SHORT).show();
            clearPasswordFields();
        } else {
            Toast.makeText(requireContext(), "Unable to update password", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearPasswordFields() {
        binding.etCurrentPassword.setText("");
        binding.etNewPassword.setText("");
        binding.etConfirmPassword.setText("");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
