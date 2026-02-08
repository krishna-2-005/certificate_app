package com.myfirstapp.certificateapp;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.myfirstapp.certificateapp.databinding.ActivityCertificateDetailBinding;

public class CertificateDetailActivity extends AppCompatActivity {

    private ActivityCertificateDetailBinding binding;
    private DatabaseHelper dbHelper;
    private int certificateId;
    private long accountId;
    private UserSessionManager sessionManager;
    private String attachmentUri;
    private String attachmentMimeType;
    private String attachmentName;
    private long attachmentSize = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCertificateDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new UserSessionManager(this);
        accountId = sessionManager.getAccountId();
        if (accountId == -1) {
            accountId = dbHelper.getDefaultAccountIdForRole("STUDENT");
        }

        certificateId = getIntent().getIntExtra("CERTIFICATE_ID", -1);

        if (certificateId != -1) {
            loadCertificateDetails();
        } else {
            Toast.makeText(this, "Error loading certificate", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.btnDeleteCertificate.setOnClickListener(v -> showDeleteConfirmation());
        binding.btnOpenAttachment.setOnClickListener(v -> openAttachment());
    }

    private void loadCertificateDetails() {
        try (Cursor cursor = dbHelper.getCertificateById(accountId, certificateId)) {
            if (cursor != null && cursor.moveToFirst()) {
                String title = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_TITLE, "");
                String issuedBy = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_ISSUED_BY, "");
                String issueDate = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_ISSUE_DATE, "");
                String certNumber = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_NUMBER, "");
                String description = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_DESCRIPTION, "");
                String category = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_CATEGORY, "");
                String status = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_STATUS, "");
                String createdAt = DatabaseHelper.getStringOrDefault(cursor, DatabaseHelper.KEY_CERT_CREATED_AT, "");
                attachmentUri = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_FILE_URI);
                attachmentName = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_FILE_NAME);
                attachmentMimeType = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_FILE_MIME_TYPE);
                attachmentSize = DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_CERT_FILE_SIZE, -1L);

                binding.tvDetailTitle.setText(title != null ? title : "N/A");
                binding.tvDetailIssuedBy.setText(issuedBy != null ? issuedBy : "N/A");
                binding.tvDetailIssueDate.setText(issueDate != null ? issueDate : "N/A");
                binding.tvDetailCertNumber.setText(certNumber != null ? certNumber : "N/A");
                binding.tvDetailDescription.setText(description != null && !description.isEmpty() ? description : "No description provided");
                binding.tvDetailCategory.setText(category != null && !category.isEmpty() ? category : "General");
                binding.tvDetailStatus.setText(status != null ? status : "Pending");
                binding.tvDetailCreatedAt.setText(createdAt != null ? createdAt : "");

                updateAttachmentCard();
            }
        }
    }

    private void updateAttachmentCard() {
        if (!TextUtils.isEmpty(attachmentUri)) {
            binding.cardAttachment.setVisibility(View.VISIBLE);
            binding.tvAttachmentName.setText(!TextUtils.isEmpty(attachmentName) ? attachmentName : getString(R.string.selected_file_fallback));
            binding.tvAttachmentInfo.setText(buildAttachmentInfo());
            binding.btnOpenAttachment.setEnabled(true);
        } else {
            binding.cardAttachment.setVisibility(View.GONE);
            binding.btnOpenAttachment.setEnabled(false);
        }
    }

    private String buildAttachmentInfo() {
        StringBuilder builder = new StringBuilder();
        if (!TextUtils.isEmpty(attachmentMimeType)) {
            builder.append(attachmentMimeType);
        }
        if (attachmentSize > 0) {
            if (builder.length() > 0) {
                builder.append(" · ");
            }
            builder.append(Formatter.formatFileSize(this, attachmentSize));
        }
        if (builder.length() == 0) {
            builder.append(getString(R.string.attachment_info_unknown));
        }
        return builder.toString();
    }

    private void openAttachment() {
        if (TextUtils.isEmpty(attachmentUri)) {
            Toast.makeText(this, R.string.message_attachment_not_available, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Uri uri = Uri.parse(attachmentUri);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            String mimeType = !TextUtils.isEmpty(attachmentMimeType) ? attachmentMimeType : "*/*";
            intent.setDataAndType(uri, mimeType);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, getString(R.string.open_attachment)));
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, R.string.error_no_app_to_open, Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(this, R.string.error_unable_to_open_attachment, Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Certificate")
                .setMessage("Are you sure you want to delete this certificate? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteCertificate())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCertificate() {
        int result = dbHelper.deleteCertificate(accountId, certificateId);
        if (result > 0) {
            Toast.makeText(this, "Certificate deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete certificate", Toast.LENGTH_SHORT).show();
        }
    }
}
