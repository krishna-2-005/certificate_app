package com.myfirstapp.certificateapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.myfirstapp.certificateapp.databinding.FragmentAdminStudentsBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminStudentsFragment extends Fragment {

    private FragmentAdminStudentsBinding binding;
    private DatabaseHelper dbHelper;
    private AdminStudentAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminStudentsBinding.inflate(inflater, container, false);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecycler();
        loadStudents();
    }

    private void setupRecycler() {
        adapter = new AdminStudentAdapter(student -> Toast.makeText(requireContext(),
                "Selected " + student.getFullName(), Toast.LENGTH_SHORT).show());
        binding.recyclerStudents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerStudents.setAdapter(adapter);
    }

    private void loadStudents() {
        List<AdminStudentItem> students = new ArrayList<>();
        try (Cursor cursor = dbHelper.getAllStudents()) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long accountId = DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_ACCOUNT_ID, 0L);
                    String userId = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_ACCOUNT_USER_ID);
                    String fullName = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_ACCOUNT_FULL_NAME);
                    String sapId = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_SAP_ID);
                    String email = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_USER_EMAIL);
                    students.add(new AdminStudentItem(accountId, fullName, sapId, email, userId));
                } while (cursor.moveToNext());
            }
        }

        if (students.isEmpty()) {
            binding.recyclerStudents.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerStudents.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        }
        adapter.submitList(students);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
