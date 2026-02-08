package com.myfirstapp.certificateapp;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.StyleSpan;
import android.util.Patterns;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.myfirstapp.certificateapp.databinding.ActivityLoginBinding;
import com.myfirstapp.certificateapp.firebase.FirebaseAuthManager;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private DatabaseHelper dbHelper;
    private UserSessionManager sessionManager;
    private FirebaseAuthManager authManager;
    private CharSequence signInButtonText;
    private final ActivityResultLauncher<Intent> createAccountLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String newEmail = result.getData().getStringExtra(RegisterActivity.EXTRA_NEW_USER_ID);
                    if (newEmail != null && binding != null) {
                        binding.etUserId.setText(newEmail);
                        binding.etPassword.setText("");
                        binding.tilUserId.setError(null);
                        binding.tilPassword.setError(null);
                        Toast.makeText(this, "Account created. Please sign in.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    signInButtonText = binding.btnSignIn.getText();

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new UserSessionManager(this);
    authManager = FirebaseAuthManager.getInstance();

        setupCreateAccountText();
        setupForgotPasswordAction();

        if (sessionManager.isLoggedIn() && sessionManager.getAccountId() != -1) {
            navigateToDashboard(sessionManager.getRole());
            finish();
            return;
        }

        if (sessionManager.shouldRemember()) {
            binding.etUserId.setText(sessionManager.getEmail());
        }

        binding.btnSignIn.setOnClickListener(v -> attemptLogin());
    }

    private void setupCreateAccountText() {
        String baseText = "Don't have an account? Create Account";
        SpannableString spannable = new SpannableString(baseText);
        int start = baseText.indexOf("Create Account");
        if (start >= 0) {
            spannable.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), start,
                    baseText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        binding.tvCreateAccount.setText(spannable);
        binding.tvCreateAccount.setOnClickListener(v ->
                createAccountLauncher.launch(new Intent(this, RegisterActivity.class)));
    }

    private void setupForgotPasswordAction() {
        binding.tvForgotPassword.setMovementMethod(LinkMovementMethod.getInstance());
        binding.tvForgotPassword.setOnClickListener(v -> {
            String email = getText(binding.etUserId).toLowerCase(Locale.ROOT);
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter your registered email to reset password.", Toast.LENGTH_SHORT).show();
                return;
            }

            authManager.resetPassword(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Password reset email sent.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Unable to send reset email. Try again later.", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void attemptLogin() {
    String email = getText(binding.etUserId).toLowerCase(Locale.ROOT);
        String password = getText(binding.etPassword);
        boolean remember = binding.cbRememberMe.isChecked();

        if (email.isEmpty()) {
            binding.tilUserId.setError("Email is required");
            return;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilUserId.setError("Enter a valid email");
            return;
        } else {
            binding.tilUserId.setError(null);
        }

        if (password.isEmpty()) {
            binding.tilPassword.setError("Password is required");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        setLoading(true);
        authManager.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        fetchUserProfileAndContinue(email, password, remember);
                    } else {
                        setLoading(false);
                        handleAuthFailure(task.getException());
                    }
                });
    }

    private void fetchUserProfileAndContinue(String email, String password, boolean remember) {
        authManager.getUserProfileByEmail(email)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        DocumentSnapshot snapshot = task.getResult().getDocuments().get(0);
                        String userId = snapshot.getString("userId");
                        String role = snapshot.getString("role");
                        String fullName = snapshot.getString("name");

                        if (userId == null || userId.trim().isEmpty()) {
                            userId = email;
                        }
                        if (role == null || role.trim().isEmpty()) {
                            role = "STUDENT";
                        }
                        long accountId = ensureLocalAccount(userId, fullName, email, password, role);
                        if (accountId == -1) {
                            setLoading(false);
                            Toast.makeText(this, "Unable to sync local account. Please try again.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        sessionManager.createLoginSession(accountId, userId, email, role, remember);
                        setLoading(false);
                        navigateToDashboard(role);
                        finish();
                    } else {
                        setLoading(false);
                        Toast.makeText(this, "Account profile not found. Please contact support.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private long ensureLocalAccount(String userId, String fullName, String email, String password, String role) {
        try (Cursor cursor = dbHelper.getAccountByUserId(userId)) {
            if (cursor != null && cursor.moveToFirst()) {
                return DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_ACCOUNT_ID, -1L);
            }
        }

        long accountId = dbHelper.createAccountWithProfile(
                userId,
                password,
                role,
                fullName != null && !fullName.trim().isEmpty() ? fullName : userId,
                email
        );

        if (accountId == -1) {
            try (Cursor cursor = dbHelper.getAccountByUserId(userId)) {
                if (cursor != null && cursor.moveToFirst()) {
                    return DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_ACCOUNT_ID, -1L);
                }
            }
        }
        return accountId;
    }

    private void handleAuthFailure(Exception exception) {
        String message = "Unable to sign in. Please try again.";
        if (exception instanceof FirebaseAuthInvalidUserException) {
            message = "Account not found. Create a new account to continue.";
        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            message = "Invalid credentials. Check your email and password.";
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void setLoading(boolean loading) {
        binding.btnSignIn.setEnabled(!loading);
        binding.btnSignIn.setText(loading ? "Signing in..." : signInButtonText);
        binding.tilUserId.setEnabled(!loading);
        binding.tilPassword.setEnabled(!loading);
        binding.etUserId.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);
        binding.cbRememberMe.setEnabled(!loading);
        binding.tvCreateAccount.setEnabled(!loading);
        binding.tvForgotPassword.setEnabled(!loading);
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if ("ADMIN".equalsIgnoreCase(role)) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(this, StudentDashboardActivity.class);
        }
        startActivity(intent);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
