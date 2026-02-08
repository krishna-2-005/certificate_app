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

import com.myfirstapp.certificateapp.databinding.FragmentAdminInternshipsBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminInternshipsFragment extends Fragment {

    private FragmentAdminInternshipsBinding binding;
    private DatabaseHelper dbHelper;
    private AdminInternshipAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminInternshipsBinding.inflate(inflater, container, false);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecycler();
        binding.fabAddInternship.setOnClickListener(v -> showAddDialog());
        loadInternships();
    }

    private void setupRecycler() {
        adapter = new AdminInternshipAdapter(item -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Remove internship")
                    .setMessage("Are you sure you want to delete this posting?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteInternship(item.getId()))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
        binding.recyclerInternships.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerInternships.setAdapter(adapter);
    }

    private void loadInternships() {
        List<AdminInternshipItem> items = new ArrayList<>();
        try (Cursor cursor = dbHelper.getAllInternships()) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_INTERNSHIP_ID, 0L);
                    String title = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_TITLE);
                    String organisation = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_ORGANIZATION);
                    String endDate = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_END_DATE);
                    String description = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_DESCRIPTION);
                    items.add(new AdminInternshipItem(id, title, organisation, endDate, description));
                } while (cursor.moveToNext());
            }
        }

        if (items.isEmpty()) {
            binding.recyclerInternships.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerInternships.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        }
        adapter.submitList(items);
    }

    private void showAddDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_internship, null, false);
        EditText inputTitle = dialogView.findViewById(R.id.inputTitle);
        EditText inputOrganisation = dialogView.findViewById(R.id.inputOrganisation);
        EditText inputLink = dialogView.findViewById(R.id.inputLink);
        EditText inputEndDate = dialogView.findViewById(R.id.inputEndDate);
        EditText inputDescription = dialogView.findViewById(R.id.inputDescription);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add internship")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String title = text(inputTitle);
                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(requireContext(), "Title is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String organisation = text(inputOrganisation);
                    String link = text(inputLink);
                    String endDate = text(inputEndDate);
                    String description = text(inputDescription);
                    addInternship(title, organisation, link, endDate, description);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void addInternship(String title, String organisation, String link, String endDate, String description) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_INTERNSHIP_TITLE, title);
        values.put(DatabaseHelper.KEY_INTERNSHIP_ORGANIZATION, organisation);
        values.put(DatabaseHelper.KEY_INTERNSHIP_LINK, link);
        values.put(DatabaseHelper.KEY_INTERNSHIP_END_DATE, endDate);
        values.put(DatabaseHelper.KEY_INTERNSHIP_DESCRIPTION, description);
        long id = dbHelper.addInternship(values);
        if (id != -1) {
            Toast.makeText(requireContext(), "Internship added", Toast.LENGTH_SHORT).show();
            loadInternships();
        } else {
            Toast.makeText(requireContext(), "Could not add internship", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteInternship(long internshipId) {
        int rows = dbHelper.deleteInternship(internshipId);
        if (rows > 0) {
            Toast.makeText(requireContext(), "Internship removed", Toast.LENGTH_SHORT).show();
            loadInternships();
        } else {
            Toast.makeText(requireContext(), "Failed to delete", Toast.LENGTH_SHORT).show();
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
