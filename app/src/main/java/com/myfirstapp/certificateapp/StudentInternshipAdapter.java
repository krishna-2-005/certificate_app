package com.myfirstapp.certificateapp;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class StudentInternshipAdapter extends RecyclerView.Adapter<StudentInternshipAdapter.InternshipViewHolder> {

    private final List<InternshipItem> items;

    public StudentInternshipAdapter(List<InternshipItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public InternshipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_internship, parent, false);
        return new InternshipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InternshipViewHolder holder, int position) {
        InternshipItem item = items.get(position);
        holder.title.setText(item.getTitle());
        holder.organisation.setText(item.getOrganisation().isEmpty() ? "Organisation not provided" : item.getOrganisation());
        holder.endDate.setText(item.getEndDate().isEmpty() ? "No closing date" : "Apply before " + item.getEndDate());
        holder.description.setText(item.getDescription().isEmpty() ? "No description shared" : item.getDescription());
        holder.btnApply.setOnClickListener(v -> handleApplyClick(v, item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class InternshipViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
    final TextView organisation;
    final TextView endDate;
    final TextView description;
        final MaterialButton btnApply;

        InternshipViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            organisation = itemView.findViewById(R.id.tvOrganisation);
            endDate = itemView.findViewById(R.id.tvEndDate);
            description = itemView.findViewById(R.id.tvDescription);
            btnApply = itemView.findViewById(R.id.btnApply);
        }
    }

    private void handleApplyClick(View view, InternshipItem item) {
        if (TextUtils.isEmpty(item.getLink())) {
            Toast.makeText(view.getContext(), "Application link not provided", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(item.getLink()));
            view.getContext().startActivity(Intent.createChooser(intent, "Open internship link"));
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(view.getContext(), "No app found to open link", Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(view.getContext(), "Unable to open link", Toast.LENGTH_SHORT).show();
        }
    }
}
