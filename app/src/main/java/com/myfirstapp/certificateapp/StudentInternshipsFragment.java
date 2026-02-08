package com.myfirstapp.certificateapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.myfirstapp.certificateapp.databinding.FragmentStudentInternshipsBinding;

import java.util.ArrayList;
import java.util.List;

public class StudentInternshipsFragment extends Fragment {

    private FragmentStudentInternshipsBinding binding;
    private final List<InternshipItem> items = new ArrayList<>();
    private StudentInternshipAdapter adapter;
    private DatabaseHelper dbHelper;

    public static StudentInternshipsFragment newInstance() {
        return new StudentInternshipsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentInternshipsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        setupRecycler();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadInternships();
    }

    private void setupRecycler() {
        adapter = new StudentInternshipAdapter(items);
        binding.recyclerInternships.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerInternships.setAdapter(adapter);
    }

    private void loadInternships() {
        items.clear();
        try (Cursor cursor = dbHelper.getAllInternships()) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = DatabaseHelper.getLongOrDefault(cursor, DatabaseHelper.KEY_INTERNSHIP_ID, 0L);
                    String title = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_TITLE);
                    String organisation = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_ORGANIZATION);
                    String link = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_LINK);
                    String endDate = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_END_DATE);
                    String description = DatabaseHelper.getStringOrNull(cursor, DatabaseHelper.KEY_INTERNSHIP_DESCRIPTION);
                    items.add(new InternshipItem(id, title, organisation, link, endDate, description));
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
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
