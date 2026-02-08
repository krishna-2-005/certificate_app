package com.myfirstapp.certificateapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.myfirstapp.certificateapp.databinding.ActivityRegisterBinding;
import com.myfirstapp.certificateapp.firebase.FirebaseAuthManager;
import com.myfirstapp.certificateapp.firebase.UserModel;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    public static final String EXTRA_NEW_USER_ID = "extra_new_user_id";

    private ActivityRegisterBinding binding;
    private DatabaseHelper dbHelper;
    private FirebaseAuthManager authManager;
    private CharSequence signUpButtonText;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    signUpButtonText = binding.btnCreateAccount.getText();

        dbHelper = DatabaseHelper.getInstance(this);
    authManager = FirebaseAuthManager.getInstance();

        setupRoleSelection();
        binding.btnCreateAccount.setOnClickListener(v -> attemptRegistration());
        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegistration() {
        clearErrors();

        String fullName = text(binding.etFullName);
    String email = text(binding.etEmail).toLowerCase(Locale.ROOT);
        String userId = text(binding.etUserId);
        String password = text(binding.etPassword);
        String confirmPassword = text(binding.etConfirmPassword);
        String selectedRole = getSelectedRole();

        boolean hasError = false;

        if (TextUtils.isEmpty(fullName)) {
            binding.tilFullName.setError("Full name is required");
            hasError = true;
        }

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email is required");
            hasError = true;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Enter a valid email");
            hasError = true;
        }

        if (TextUtils.isEmpty(userId)) {
            binding.tilUserId.setError("User ID is required");
            hasError = true;
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password is required");
            hasError = true;
        } else if (password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            hasError = true;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            binding.tilConfirmPassword.setError("Confirm your password");
            hasError = true;
        } else if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            hasError = true;
        }

        if (TextUtils.isEmpty(selectedRole)) {
            Toast.makeText(this, "Select an account type", Toast.LENGTH_SHORT).show();
            hasError = true;
        }

        if (hasError) {
            return;
        }

        if (dbHelper.isUserIdExists(userId)) {
            binding.tilUserId.setError("User ID already exists");
            return;
        }
        setRegistrationLoading(true);
        authManager.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, authTask -> {
                    if (!authTask.isSuccessful() || authTask.getResult() == null || authTask.getResult().getUser() == null) {
                        setRegistrationLoading(false);
                        handleRegistrationFailure(authTask.getException());
                        return;
                    }

                    UserModel userModel = new UserModel(userId, email, fullName, selectedRole.toUpperCase());
                    authManager.createUserProfile(userModel)
                            .addOnSuccessListener(unused -> {
                                long accountId = dbHelper.createAccountWithProfile(userId, password, selectedRole, fullName, email);
                                if (accountId == -1) {
                                    Toast.makeText(this, "Account created in Firebase, but local sync failed.", Toast.LENGTH_LONG).show();
                                } else {
                                    Toast.makeText(this, "Account created. Sign in to continue.", Toast.LENGTH_SHORT).show();
                                }
                                authManager.signOut();
                                Intent result = new Intent();
                                result.putExtra(EXTRA_NEW_USER_ID, email);
                                setResult(Activity.RESULT_OK, result);
                                setRegistrationLoading(false);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                setRegistrationLoading(false);
                                Toast.makeText(this, "Unable to save profile. Try again.", Toast.LENGTH_SHORT).show();
                                if (authTask.getResult() != null && authTask.getResult().getUser() != null) {
                                    authTask.getResult().getUser().delete();
                                }
                                authManager.signOut();
                            });
                });
    }

    private void setRegistrationLoading(boolean loading) {
        binding.btnCreateAccount.setEnabled(!loading);
        binding.btnCreateAccount.setText(loading ? "Creating account..." : signUpButtonText);
        binding.tilFullName.setEnabled(!loading);
        binding.tilEmail.setEnabled(!loading);
        binding.tilUserId.setEnabled(!loading);
        binding.tilPassword.setEnabled(!loading);
        binding.tilConfirmPassword.setEnabled(!loading);
        binding.etFullName.setEnabled(!loading);
        binding.etEmail.setEnabled(!loading);
        binding.etUserId.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);
        binding.etConfirmPassword.setEnabled(!loading);
        binding.chipRoleGroup.setEnabled(!loading);
        binding.chipRoleStudent.setEnabled(!loading);
        binding.chipRoleAdmin.setEnabled(!loading);
        binding.tvBackToLogin.setEnabled(!loading);
    }

    private void handleRegistrationFailure(Exception exception) {
        String message = "Unable to create account. Try again.";
        if (exception instanceof FirebaseAuthWeakPasswordException) {
            message = "Password is too weak. Use at least 6 characters.";
        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            message = "Enter a valid email address.";
        } else if (exception instanceof FirebaseAuthUserCollisionException) {
            message = "An account with this email already exists.";
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void clearErrors() {
        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilUserId.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
    }

    private String text(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void setupRoleSelection() {
        binding.chipRoleStudent.setChecked(true);
        binding.chipRoleGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                binding.chipRoleStudent.setChecked(true);
            }
        });
    }

    private String getSelectedRole() {
        int checkedId = binding.chipRoleGroup.getCheckedChipId();
        if (checkedId == View.NO_ID) {
            return null;
        }
        Chip selected = binding.chipRoleGroup.findViewById(checkedId);
        if (selected == null) {
            return null;
        }
        CharSequence text = selected.getText();
        if (text == null) {
            return null;
        }
        String roleText = text.toString().trim().toUpperCase();
        if (roleText.contains("ADMIN")) {
            return "ADMIN";
        }
        return "STUDENT";
    }
}
