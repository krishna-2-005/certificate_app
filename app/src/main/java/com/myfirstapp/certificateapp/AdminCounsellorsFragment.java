package com.myfirstapp.certificateapp;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.myfirstapp.certificateapp.databinding.FragmentAdminCounsellorsBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminCounsellorsFragment extends Fragment {

    private FragmentAdminCounsellorsBinding binding;
    private DatabaseHelper dbHelper;
    private AdminCounsellorAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminCounsellorsBinding.inflate(inflater, container, false);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecycler();
        binding.fabAddCounsellor.setOnClickListener(v -> showAddDialog());
        loadCounsellors();
    }

    private void setupRecycler() {
        adapter = new AdminCounsellorAdapter(item -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Remove team member")
                    .setMessage("Delete this counsellor from the team?")
                    .setPositiveButton("Remove", (dialog, which) -> deleteCounsellor(item.getId()))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
        binding.recyclerCounsellors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCounsellors.setAdapter(adapter);
    }

    private void loadCounsellors() {
        List<AdminCounsellorItem> items = new ArrayList<>();
        try (Cursor cursor = dbHelper.getAllCounsellors()) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_COUNSELLOR_ID, 0L);
                    String name = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_COUNSELLOR_NAME);
                    String email = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_COUNSELLOR_EMAIL);
                    String certifications = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_COUNSELLOR_CERTIFICATIONS);
                    String assigned = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_COUNSELLOR_ASSIGNED_USERS);
                    items.add(new AdminCounsellorItem(id, name, email, certifications, assigned));
                } while (cursor.moveToNext());
            }
        }

        if (items.isEmpty()) {
            binding.recyclerCounsellors.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerCounsellors.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        }
        adapter.submitList(items);
    }

    private void showAddDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_counsellor, null, false);
        EditText inputName = dialogView.findViewById(R.id.inputName);
        EditText inputEmail = dialogView.findViewById(R.id.inputEmail);
        EditText inputPassword = dialogView.findViewById(R.id.inputPassword);
        EditText inputCertifications = dialogView.findViewById(R.id.inputCertifications);
        EditText inputAssigned = dialogView.findViewById(R.id.inputAssigned);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add team member")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = text(inputName);
                    String email = text(inputEmail);
                    String password = text(inputPassword);
                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                        Toast.makeText(requireContext(), "Name, email and password are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    addCounsellor(name, email, password, text(inputCertifications), text(inputAssigned));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void addCounsellor(String name, String email, String password, String certifications, String assignedUsers) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_COUNSELLOR_NAME, name);
        values.put(DatabaseHelper.KEY_COUNSELLOR_EMAIL, email);
        values.put(DatabaseHelper.KEY_COUNSELLOR_PASSWORD, password);
        values.put(DatabaseHelper.KEY_COUNSELLOR_CERTIFICATIONS, certifications);
        values.put(DatabaseHelper.KEY_COUNSELLOR_ASSIGNED_USERS, assignedUsers);
        long id = dbHelper.addCounsellor(values);
        if (id != -1) {
            Toast.makeText(requireContext(), "Team member added", Toast.LENGTH_SHORT).show();
            loadCounsellors();
        } else {
            Toast.makeText(requireContext(), "Unable to add team member", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteCounsellor(long counsellorId) {
        int rows = dbHelper.deleteCounsellor(counsellorId);
        if (rows > 0) {
            Toast.makeText(requireContext(), "Removed", Toast.LENGTH_SHORT).show();
            loadCounsellors();
        } else {
            Toast.makeText(requireContext(), "Failed to remove", Toast.LENGTH_SHORT).show();
        }
    }

    private String text(EditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
