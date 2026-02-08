package com.myfirstapp.certificateapp;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.myfirstapp.certificateapp.databinding.ItemCertificateBinding;

import java.util.List;

public class CertificateAdapter extends RecyclerView.Adapter<CertificateAdapter.CertificateViewHolder> {

    private List<Certificate> certificates;
    private OnCertificateClickListener listener;

    public interface OnCertificateClickListener {
        void onCertificateClick(Certificate certificate);
    }

    public CertificateAdapter(List<Certificate> certificates, OnCertificateClickListener listener) {
        this.certificates = certificates;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CertificateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCertificateBinding binding = ItemCertificateBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CertificateViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CertificateViewHolder holder, int position) {
        Certificate certificate = certificates.get(position);
        holder.bind(certificate, listener);
    }

    @Override
    public int getItemCount() {
        return certificates.size();
    }

    static class CertificateViewHolder extends RecyclerView.ViewHolder {
        private ItemCertificateBinding binding;

        public CertificateViewHolder(ItemCertificateBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Certificate certificate, OnCertificateClickListener listener) {
            binding.tvCertificateTitle.setText(certificate.getTitle());
            binding.tvIssuedBy.setText("Issued by: " + (certificate.getIssuedBy() != null ? certificate.getIssuedBy() : "N/A"));
            binding.tvIssueDate.setText("Date: " + (certificate.getIssueDate() != null ? certificate.getIssueDate() : "N/A"));
            
            if (certificate.getCategory() != null && !certificate.getCategory().isEmpty()) {
                binding.tvCategory.setText(certificate.getCategory());
            } else {
                binding.tvCategory.setText("General");
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCertificateClick(certificate);
                }
            });

            if (certificate.hasAttachment()) {
                binding.layoutActions.setVisibility(View.VISIBLE);
                binding.btnDownload.setVisibility(View.VISIBLE);
                binding.btnDownload.setOnClickListener(v -> openAttachment(v.getContext(), certificate));
            } else {
                binding.layoutActions.setVisibility(View.GONE);
                binding.btnDownload.setVisibility(View.GONE);
                binding.btnDownload.setOnClickListener(null);
            }

            binding.btnEdit.setVisibility(View.GONE);
            binding.btnDelete.setVisibility(View.GONE);
        }

        private void openAttachment(Context context, Certificate certificate) {
            String uriString = certificate.getFileUri();
            if (TextUtils.isEmpty(uriString)) {
                Toast.makeText(context, context.getString(R.string.message_attachment_not_available), Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Uri uri = Uri.parse(uriString);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                String mimeType = !TextUtils.isEmpty(certificate.getFileMimeType()) ? certificate.getFileMimeType() : "*/*";
                intent.setDataAndType(uri, mimeType);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(Intent.createChooser(intent, context.getString(R.string.open_attachment)));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(context, context.getString(R.string.error_no_app_to_open), Toast.LENGTH_SHORT).show();
            } catch (Exception ex) {
                Toast.makeText(context, context.getString(R.string.error_unable_to_open_attachment), Toast.LENGTH_SHORT).show();
            }
        }
    }
}
