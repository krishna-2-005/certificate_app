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

public class AdminInternshipAdapter extends RecyclerView.Adapter<AdminInternshipAdapter.InternshipViewHolder> {

    public interface InternshipActionListener {
        void onDelete(AdminInternshipItem item);
    }

    private final List<AdminInternshipItem> items = new ArrayList<>();
    private final InternshipActionListener listener;

    public AdminInternshipAdapter(InternshipActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<AdminInternshipItem> internships) {
        items.clear();
        if (internships != null) {
            items.addAll(internships);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InternshipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_internship, parent, false);
        return new InternshipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InternshipViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class InternshipViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleView;
        private final TextView companyView;
        private final TextView endDateView;
        private final TextView descriptionView;
        private final MaterialButton deleteButton;

        InternshipViewHolder(@NonNull View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.tvTitle);
            companyView = itemView.findViewById(R.id.tvCompany);
            endDateView = itemView.findViewById(R.id.tvEndDate);
            descriptionView = itemView.findViewById(R.id.tvDescription);
            deleteButton = itemView.findViewById(R.id.btnDelete);
        }

        void bind(AdminInternshipItem item, InternshipActionListener listener) {
            titleView.setText(item.getTitle());
            companyView.setText(item.getOrganization().isEmpty() ? "Organisation not set" : item.getOrganization());
            endDateView.setText(item.getEndDate().isEmpty() ? "No closing date" : "Apply before " + item.getEndDate());
            descriptionView.setText(item.getDescription().isEmpty() ? "No description" : item.getDescription());
            deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(item);
                }
            });
        }
    }
}
