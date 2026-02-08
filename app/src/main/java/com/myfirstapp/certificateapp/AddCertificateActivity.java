package com.myfirstapp.certificateapp;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.myfirstapp.certificateapp.databinding.ActivityAddCertificateBinding;

import java.util.Calendar;
import java.util.Locale;

public class AddCertificateActivity extends AppCompatActivity {

    private ActivityAddCertificateBinding binding;
    private DatabaseHelper dbHelper;
    private UserSessionManager sessionManager;
    private long accountId;
    private Uri selectedFileUri;
    private String selectedFileName;
    private String selectedMimeType;
    private long selectedFileSize = -1L;

    private final ActivityResultLauncher<String[]> pickFileLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    selectedFileUri = uri;
                    selectedFileName = resolveDisplayName(uri);
                    selectedMimeType = resolveMimeType(uri, selectedFileName);
                    selectedFileSize = resolveFileSize(uri);
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException ignored) {
                        // uri may not support persistable permissions; safe to continue
                    }
                    updateAttachmentPreview();
                } else {
                    clearSelectedFile();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddCertificateBinding.inflate(getLayoutInflater());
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

        setupCategoryDropdown();
        setupDatePicker();
        setupUploadButton();
        clearSelectedFile();

        binding.btnSaveCertificate.setOnClickListener(v -> saveCertificate());
    }

    private void setupCategoryDropdown() {
        String[] categories = getResources().getStringArray(R.array.certificate_categories);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        binding.actvCategory.setAdapter(adapter);
    }

    private void setupDatePicker() {
        binding.etIssueDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddCertificateActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        binding.etIssueDate.setText(date);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void setupUploadButton() {
    binding.btnUploadCertificate.setOnClickListener(v -> pickFileLauncher.launch(new String[]{"*/*"}));
    }

    private void updateAttachmentPreview() {
        if (selectedFileUri == null) {
            clearSelectedFile();
            return;
        }

        binding.cardPreview.setVisibility(View.VISIBLE);
        String displayName = !TextUtils.isEmpty(selectedFileName)
                ? selectedFileName
                : getString(R.string.selected_file_fallback);
        binding.tvSelectedFile.setText(displayName);

        if (isImageMimeType(selectedMimeType, selectedFileUri)) {
            binding.imgCertificatePreview.setVisibility(View.VISIBLE);
            binding.layoutDocumentPreview.setVisibility(View.GONE);
            binding.imgCertificatePreview.setImageURI(selectedFileUri);
        } else {
            binding.imgCertificatePreview.setVisibility(View.GONE);
            binding.layoutDocumentPreview.setVisibility(View.VISIBLE);
            binding.tvDocumentName.setText(displayName);
            binding.tvDocumentInfo.setText(buildDocumentInfo());
        }
    }

    private void clearSelectedFile() {
        selectedFileUri = null;
        selectedMimeType = null;
        selectedFileName = null;
        selectedFileSize = -1L;
        binding.cardPreview.setVisibility(View.GONE);
        binding.imgCertificatePreview.setVisibility(View.GONE);
        binding.imgCertificatePreview.setImageDrawable(null);
        binding.layoutDocumentPreview.setVisibility(View.GONE);
        binding.tvDocumentName.setText("");
        binding.tvDocumentInfo.setText("");
        binding.tvSelectedFile.setText(getString(R.string.no_file_selected));
    }

    private String resolveDisplayName(Uri uri) {
        String displayName = null;
        try (Cursor cursor = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0 && !cursor.isNull(index)) {
                    displayName = cursor.getString(index);
                }
            }
        } catch (Exception ignored) {
            // best-effort: fall back below
        }
        if (displayName == null || displayName.isEmpty()) {
            displayName = uri.getLastPathSegment();
        }
        return displayName != null ? displayName : getString(R.string.selected_file_fallback);
    }

    private long resolveFileSize(Uri uri) {
        long size = -1L;
        try (Cursor cursor = getContentResolver().query(uri, new String[]{OpenableColumns.SIZE}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (index >= 0 && !cursor.isNull(index)) {
                    size = cursor.getLong(index);
                }
            }
        } catch (Exception ignored) {
            // best-effort
        }
        return size;
    }

    private String resolveMimeType(Uri uri, String displayName) {
        String mimeType = getContentResolver().getType(uri);
        if (!TextUtils.isEmpty(mimeType)) {
            return mimeType;
        }
        String extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString());
        if (!TextUtils.isEmpty(extension)) {
            String mapped = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
            if (!TextUtils.isEmpty(mapped)) {
                return mapped;
            }
        }
        if (!TextUtils.isEmpty(displayName) && displayName.contains(".")) {
            String extFromName = displayName.substring(displayName.lastIndexOf('.') + 1);
            if (!TextUtils.isEmpty(extFromName)) {
                String mapped = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extFromName.toLowerCase());
                if (!TextUtils.isEmpty(mapped)) {
                    return mapped;
                }
            }
        }
        return null;
    }

    private boolean isImageMimeType(String mimeType, Uri uri) {
        if (!TextUtils.isEmpty(mimeType)) {
            return mimeType.startsWith("image/");
        }
        String extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString());
        if (!TextUtils.isEmpty(extension)) {
            String mapped = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
            return mapped != null && mapped.startsWith("image/");
        }
        return false;
    }

    private String buildDocumentInfo() {
        StringBuilder builder = new StringBuilder();
        if (!TextUtils.isEmpty(selectedMimeType)) {
            builder.append(selectedMimeType);
        }
        if (selectedFileSize > 0) {
            if (builder.length() > 0) {
                builder.append(" · ");
            }
            builder.append(formatFileSize(selectedFileSize));
        }
        if (builder.length() == 0) {
            builder.append(getString(R.string.attachment_info_unknown));
        }
        return builder.toString();
    }

    private String formatFileSize(long sizeInBytes) {
        if (sizeInBytes <= 0) {
            return getString(R.string.attachment_info_unknown);
        }
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        double size = sizeInBytes;
        int unitIndex = 0;
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        return String.format(Locale.getDefault(), "%.1f %s", size, units[unitIndex]);
    }

    private void saveCertificate() {
        String title = binding.etCertificateTitle.getText().toString().trim();
        String issuedBy = binding.etIssuedBy.getText().toString().trim();
        String issueDate = binding.etIssueDate.getText().toString().trim();
        String certNumber = binding.etCertificateNumber.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String category = binding.actvCategory.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etCertificateTitle.setError("Title is required");
            binding.etCertificateTitle.requestFocus();
            return;
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_CERT_ACCOUNT_ID, accountId);
        values.put(DatabaseHelper.KEY_CERT_TITLE, title);
        values.put(DatabaseHelper.KEY_CERT_ISSUED_BY, issuedBy);
        values.put(DatabaseHelper.KEY_CERT_ISSUE_DATE, issueDate);
        values.put(DatabaseHelper.KEY_CERT_NUMBER, certNumber);
        values.put(DatabaseHelper.KEY_CERT_DESCRIPTION, description);
        values.put(DatabaseHelper.KEY_CERT_CATEGORY, category);
        values.put(DatabaseHelper.KEY_CERT_FILE_URI, selectedFileUri != null ? selectedFileUri.toString() : "");
        values.put(DatabaseHelper.KEY_CERT_FILE_NAME, !TextUtils.isEmpty(selectedFileName) ? selectedFileName : "");
        values.put(DatabaseHelper.KEY_CERT_FILE_MIME_TYPE, !TextUtils.isEmpty(selectedMimeType) ? selectedMimeType : "");
        if (selectedFileSize >= 0) {
            values.put(DatabaseHelper.KEY_CERT_FILE_SIZE, selectedFileSize);
        } else {
            values.putNull(DatabaseHelper.KEY_CERT_FILE_SIZE);
        }
        values.put(DatabaseHelper.KEY_CERT_STATUS, "Pending");

        long result = dbHelper.addCertificate(values);

        if (result != -1) {
            Toast.makeText(this, "Certificate added successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add certificate", Toast.LENGTH_SHORT).show();
        }
    }
}
