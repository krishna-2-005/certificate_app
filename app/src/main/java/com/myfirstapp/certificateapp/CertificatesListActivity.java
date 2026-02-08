package com.myfirstapp.certificateapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.myfirstapp.certificateapp.databinding.ActivityCertificatesListBinding;

import java.util.ArrayList;
import java.util.List;

public class CertificatesListActivity extends AppCompatActivity {

    private ActivityCertificatesListBinding binding;
    private DatabaseHelper dbHelper;
    private CertificateAdapter adapter;
    private List<Certificate> certificateList;
    private UserSessionManager sessionManager;
    private long accountId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCertificatesListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = DatabaseHelper.getInstance(this);
    sessionManager = new UserSessionManager(this);
    accountId = resolveAccountId();
        certificateList = new ArrayList<>();

        setupRecyclerView();
        loadCertificates();

        binding.fabAddCertificate.setOnClickListener(v -> {
            Intent intent = new Intent(CertificatesListActivity.this, AddCertificateActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        adapter = new CertificateAdapter(certificateList, certificate -> {
            Intent intent = new Intent(CertificatesListActivity.this, CertificateDetailActivity.class);
            intent.putExtra("CERTIFICATE_ID", certificate.getId());
            startActivity(intent);
        });
        binding.recyclerViewCertificates.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewCertificates.setAdapter(adapter);
    }

    private void loadCertificates() {
        certificateList.clear();
        try (Cursor cursor = dbHelper.getCertificatesForAccount(accountId)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Certificate cert = new Certificate();
                    cert.setId(DatabaseHelper.getIntOrDefault(cursor, DatabaseHelper.KEY_CERT_ID, 0));
                    cert.setTitle(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_TITLE));
                    cert.setIssuedBy(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_ISSUED_BY));
                    cert.setIssueDate(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_ISSUE_DATE));
                    cert.setCertificateNumber(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_NUMBER));
                    cert.setDescription(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_DESCRIPTION));
                    cert.setFileUri(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_FILE_URI));
                    cert.setFileName(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_FILE_NAME));
                    cert.setFileMimeType(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_FILE_MIME_TYPE));
                    cert.setFileSizeBytes(DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_CERT_FILE_SIZE, -1L));
                    cert.setCategory(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_CATEGORY));
                    cert.setStatus(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_STATUS));
                    cert.setCreatedAt(DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_CERT_CREATED_AT));
                    certificateList.add(cert);
                } while (cursor.moveToNext());
            }
        }

        if (certificateList.isEmpty()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.recyclerViewCertificates.setVisibility(View.GONE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.recyclerViewCertificates.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCertificates();
    }

    private long resolveAccountId() {
        long id = sessionManager.getAccountId();
        if (id != -1) {
            return id;
        }
        long fallback = dbHelper.getDefaultAccountIdForRole("STUDENT");
        if (fallback != -1) {
            sessionManager.createLoginSession(fallback, "student01", "", "STUDENT", false);
            return fallback;
        }
        return -1;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_certificates, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            // TODO: Implement search
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
