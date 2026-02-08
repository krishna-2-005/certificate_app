package com.myfirstapp.certificateapp;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class AdminCertificateAdapter extends RecyclerView.Adapter<AdminCertificateAdapter.CertificateViewHolder> {

    public interface CertificateActionListener {
        void onChangeStatus(AdminCertificateItem item, String newStatus);
        void onViewDetails(AdminCertificateItem item);
    }

    private final List<AdminCertificateItem> items = new ArrayList<>();
    private final CertificateActionListener listener;

    public AdminCertificateAdapter(CertificateActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<AdminCertificateItem> certificates) {
        items.clear();
        if (certificates != null) {
            items.addAll(certificates);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CertificateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_certificate, parent, false);
        return new CertificateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CertificateViewHolder holder, int position) {
        AdminCertificateItem item = items.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CertificateViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleView;
        private final TextView studentView;
        private final TextView issueInfoView;
        private final TextView statusView;
        private final MaterialButton pendingButton;
        private final MaterialButton verifyButton;
        private final MaterialButton rejectButton;

        CertificateViewHolder(@NonNull View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.tvTitle);
            studentView = itemView.findViewById(R.id.tvStudentName);
            issueInfoView = itemView.findViewById(R.id.tvIssueInfo);
            statusView = itemView.findViewById(R.id.tvStatus);
            pendingButton = itemView.findViewById(R.id.btnSetPending);
            verifyButton = itemView.findViewById(R.id.btnVerify);
            rejectButton = itemView.findViewById(R.id.btnReject);
        }

        void bind(AdminCertificateItem item, CertificateActionListener listener) {
            Certificate certificate = item.getCertificate();
            titleView.setText(certificate.getTitle() != null ? certificate.getTitle() : "Untitled");
            studentView.setText(item.getStudentName().isEmpty() ? "Unknown student" : item.getStudentName());

            String issuedBy = certificate.getIssuedBy() != null ? certificate.getIssuedBy() : "Unknown issuer";
            String issueDate = certificate.getIssueDate() != null ? certificate.getIssueDate() : "Unknown date";
            issueInfoView.setText(issuedBy + " | " + issueDate);

            applyStatusChip(certificate.getStatus());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onViewDetails(item);
                }
            });

            pendingButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onChangeStatus(item, "Pending");
                }
            });
            verifyButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onChangeStatus(item, "Verified");
                }
            });
            rejectButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onChangeStatus(item, "Rejected");
                }
            });
        }

        private void applyStatusChip(String status) {
            String normalized = status != null ? status : "Pending";
            statusView.setText(normalized);
            Drawable background;
            int textColor;
            switch (normalized) {
                case "Verified":
                    background = ContextCompat.getDrawable(itemView.getContext(), R.drawable.bg_status_chip_verified);
                    textColor = ContextCompat.getColor(itemView.getContext(), R.color.statusVerifiedText);
                    break;
                case "Rejected":
                    background = ContextCompat.getDrawable(itemView.getContext(), R.drawable.bg_status_chip_rejected);
                    textColor = ContextCompat.getColor(itemView.getContext(), R.color.statusRejectedText);
                    break;
                default:
                    background = ContextCompat.getDrawable(itemView.getContext(), R.drawable.bg_status_chip_pending);
                    textColor = ContextCompat.getColor(itemView.getContext(), R.color.statusPendingText);
                    break;
            }
            statusView.setBackground(background);
            statusView.setTextColor(textColor);
        }
    }
}
