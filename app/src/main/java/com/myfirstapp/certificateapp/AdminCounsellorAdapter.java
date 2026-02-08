package com.myfirstapp.certificateapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class AdminCounsellorAdapter extends RecyclerView.Adapter<AdminCounsellorAdapter.CounsellorViewHolder> {

    public interface CounsellorActionListener {
        void onDelete(AdminCounsellorItem item);
    }

    private final List<AdminCounsellorItem> items = new ArrayList<>();
    private final CounsellorActionListener listener;

    public AdminCounsellorAdapter(CounsellorActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<AdminCounsellorItem> counsellors) {
        items.clear();
        if (counsellors != null) {
            items.addAll(counsellors);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CounsellorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_counsellor, parent, false);
        return new CounsellorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CounsellorViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CounsellorViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameView;
        private final TextView emailView;
        private final TextView certificationsView;
        private final TextView assignedView;
        private final MaterialButton deleteButton;

        CounsellorViewHolder(@NonNull View itemView) {
            super(itemView);
            nameView = itemView.findViewById(R.id.tvName);
            emailView = itemView.findViewById(R.id.tvEmail);
            certificationsView = itemView.findViewById(R.id.tvCertifications);
            assignedView = itemView.findViewById(R.id.tvAssignments);
            deleteButton = itemView.findViewById(R.id.btnDelete);
        }

        void bind(AdminCounsellorItem item, CounsellorActionListener listener) {
            nameView.setText(item.getName());
            emailView.setText(item.getEmail());
            certificationsView.setText(item.getCertifications().isEmpty() ? "No certifications listed" : item.getCertifications());
            assignedView.setText(item.getAssignedUsers().isEmpty() ? "Assigned Students: None" : "Assigned Students: " + item.getAssignedUsers());
            deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(item);
                }
            });
        }
    }
}
