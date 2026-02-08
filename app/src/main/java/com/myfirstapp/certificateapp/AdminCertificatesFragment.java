package com.myfirstapp.certificateapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.myfirstapp.certificateapp.databinding.FragmentAdminCertificatesBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminCertificatesFragment extends Fragment {

    private FragmentAdminCertificatesBinding binding;
    private DatabaseHelper dbHelper;
    private AdminCertificateAdapter adapter;
    private final List<AdminCertificateItem> allItems = new ArrayList<>();
    private String currentFilter = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminCertificatesBinding.inflate(inflater, container, false);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecycler();
        setupChips();
        loadCertificates();
    }

    private void setupRecycler() {
        adapter = new AdminCertificateAdapter(new AdminCertificateAdapter.CertificateActionListener() {
            @Override
            public void onChangeStatus(AdminCertificateItem item, String newStatus) {
                Certificate certificate = item.getCertificate();
                int rows = dbHelper.updateCertificateStatus(certificate.getAccountId(), certificate.getId(), newStatus);
                if (rows > 0) {
                    Toast.makeText(requireContext(), "Status updated", Toast.LENGTH_SHORT).show();
                    loadCertificates();
                } else {
                    Toast.makeText(requireContext(), "Unable to update status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onViewDetails(AdminCertificateItem item) {
                showCertificateDetailDialog(item.getCertificate(), item.getStudentName(), item.getStudentUserId());
            }
        });
        binding.recyclerCertificates.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCertificates.setAdapter(adapter);
    }

    private void setupChips() {
        binding.chipStatusAll.setChecked(true);
        binding.chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds == null || checkedIds.isEmpty()) {
                return;
            }
            Integer checkedId = checkedIds.get(0);
            if (checkedId == null || checkedId == View.NO_ID) {
                return;
            }
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                currentFilter = chip.getText().toString();
                applyFilter();
            }
        });
    }

    private void loadCertificates() {
        allItems.clear();
        try (Cursor cursor = dbHelper.getAllCertificatesForAdmin()) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Certificate certificate = new Certificate();
                    certificate.setId(getInt(cursor, DatabaseHelper.KEY_CERT_ID));
                    certificate.setTitle(getString(cursor, DatabaseHelper.KEY_CERT_TITLE));
                    certificate.setIssuedBy(getString(cursor, DatabaseHelper.KEY_CERT_ISSUED_BY));
                    certificate.setIssueDate(getString(cursor, DatabaseHelper.KEY_CERT_ISSUE_DATE));
                    certificate.setCertificateNumber(getString(cursor, DatabaseHelper.KEY_CERT_NUMBER));
                    certificate.setDescription(getString(cursor, DatabaseHelper.KEY_CERT_DESCRIPTION));
                    certificate.setCategory(getString(cursor, DatabaseHelper.KEY_CERT_CATEGORY));
                    certificate.setStatus(getString(cursor, DatabaseHelper.KEY_CERT_STATUS));
                    certificate.setCreatedAt(getString(cursor, DatabaseHelper.KEY_CERT_CREATED_AT));
                    certificate.setAccountId(getLong(cursor, DatabaseHelper.KEY_CERT_ACCOUNT_ID));
                    certificate.setFileUri(getString(cursor, DatabaseHelper.KEY_CERT_FILE_URI));
                    certificate.setFileName(getString(cursor, DatabaseHelper.KEY_CERT_FILE_NAME));
                    certificate.setFileMimeType(getString(cursor, DatabaseHelper.KEY_CERT_FILE_MIME_TYPE));
                    certificate.setFileSizeBytes(getLong(cursor, DatabaseHelper.KEY_CERT_FILE_SIZE));

                    String studentName = getString(cursor, "student_full_name");
                    String studentUserId = getString(cursor, "student_user_id");

                    allItems.add(new AdminCertificateItem(certificate, studentName, studentUserId));
                } while (cursor.moveToNext());
            }
        }
        applyFilter();
    }

    private String getString(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        if (index == -1 || cursor.isNull(index)) {
            return null;
        }
        return cursor.getString(index);
    }

    private int getInt(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        if (index == -1 || cursor.isNull(index)) {
            return 0;
        }
        return cursor.getInt(index);
    }

    private long getLong(Cursor cursor, String columnName) {
        int index = cursor.getColumnIndex(columnName);
        if (index == -1 || cursor.isNull(index)) {
            return 0L;
        }
        return cursor.getLong(index);
    }

    private void applyFilter() {
        List<AdminCertificateItem> filtered = new ArrayList<>();
        for (AdminCertificateItem item : allItems) {
            if ("All".equalsIgnoreCase(currentFilter)) {
                filtered.add(item);
            } else if (item.getCertificate().getStatus() != null && item.getCertificate().getStatus().equalsIgnoreCase(currentFilter)) {
                filtered.add(item);
            }
        }
        if (filtered.isEmpty()) {
            binding.recyclerCertificates.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerCertificates.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        }
        adapter.submitList(filtered);
    }

    private void showCertificateDetailDialog(Certificate certificate, String studentName, String userId) {
        StringBuilder builder = new StringBuilder();
        builder.append("Student: ").append(studentName != null && !studentName.isEmpty() ? studentName : "Unknown").append('\n');
        builder.append("User ID: ").append(userId != null ? userId : "").append('\n');
        builder.append("Issued By: ").append(certificate.getIssuedBy() != null ? certificate.getIssuedBy() : "").append('\n');
        builder.append("Issue Date: ").append(certificate.getIssueDate() != null ? certificate.getIssueDate() : "").append('\n');
        builder.append("Category: ").append(certificate.getCategory() != null ? certificate.getCategory() : "").append('\n');
        builder.append("Description: ").append(certificate.getDescription() != null ? certificate.getDescription() : "No description");

        new AlertDialog.Builder(requireContext())
                .setTitle(certificate.getTitle() != null ? certificate.getTitle() : "Certificate")
                .setMessage(builder.toString())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
