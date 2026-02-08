package com.myfirstapp.certificateapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdminStudentAdapter extends RecyclerView.Adapter<AdminStudentAdapter.StudentViewHolder> {

    public interface OnStudentClickListener {
        void onStudentClick(AdminStudentItem student);
    }

    private final List<AdminStudentItem> items = new ArrayList<>();
    private final OnStudentClickListener listener;

    public AdminStudentAdapter(OnStudentClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<AdminStudentItem> students) {
        items.clear();
        if (students != null) {
            items.addAll(students);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        AdminStudentItem student = items.get(position);
        holder.bind(student, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameView;
        private final TextView emailView;
        private final TextView sapView;
        private final TextView userIdView;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            nameView = itemView.findViewById(R.id.tvName);
            emailView = itemView.findViewById(R.id.tvEmail);
            sapView = itemView.findViewById(R.id.tvSapId);
            userIdView = itemView.findViewById(R.id.tvUserId);
        }

        void bind(AdminStudentItem student, OnStudentClickListener listener) {
            nameView.setText(student.getFullName());
            emailView.setText(student.getEmail());
            sapView.setText(student.getSapId().isEmpty() ? "Not provided" : student.getSapId());
            userIdView.setText(student.getUserId());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStudentClick(student);
                }
            });
        }
    }
}
