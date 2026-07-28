package com.example.projectpmd_volunteerme.ui.certificates;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.model.Certificate;
import com.google.android.material.chip.Chip;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying certificates in a RecyclerView
 */
public class CertificateAdapter extends RecyclerView.Adapter<CertificateAdapter.CertificateViewHolder> {

    private final List<Certificate> certificates;
    private final Context context;
    private final SimpleDateFormat dateFormat;

    public CertificateAdapter(Context context, List<Certificate> certificates) {
        this.context = context;
        this.certificates = new ArrayList<>(certificates);
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
    }

    @NonNull
    @Override
    public CertificateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_certificate, parent, false);
        return new CertificateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CertificateViewHolder holder, int position) {
        try {
            Certificate certificate = certificates.get(position);
            
            // Set certificate data
            holder.tvTitle.setText(certificate.getCertificateTitle() != null ? 
                certificate.getCertificateTitle() : "Untitled Certificate");
            
            // Organization name can be null for automated certificates
            String orgName = certificate.getOrganizationName();
            holder.tvOrganization.setText(orgName != null ? orgName : "");
            
            // Format and set date
            if (certificate.getIssueDate() != null) {
                holder.tvDate.setText(String.format("Issued: %s", dateFormat.format(certificate.getIssueDate())));
            } else {
                holder.tvDate.setText("Issued: Unknown date");
            }

            // Set hours if available
            if (holder.tvHours != null) {
                holder.tvHours.setText(String.format(Locale.getDefault(), "%d hours", certificate.getHoursCompleted()));
            }
            
            // Set verification status
            if (certificate.isVerified()) {
                holder.chipStatus.setText(R.string.certificate_approved);
                holder.chipStatus.setChipBackgroundColorResource(R.color.sage_green_light);
            } else {
                holder.chipStatus.setText(R.string.certificate_pending);
                holder.chipStatus.setChipBackgroundColorResource(R.color.pastel_yellow);
            }
            
            // Set click listener to open certificate details
            holder.cardView.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(context, CertificateDetailActivity.class);
                    intent.putExtra("CERTIFICATE_ID", certificate.getId());
                    context.startActivity(intent);
                } catch (Exception e) {
                    // Handle any errors that might occur when starting the activity
                    Log.e("CertificateAdapter", "Error opening certificate details", e);
                    Toast.makeText(context, "Error opening certificate details", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Log.e("CertificateAdapter", "Error binding certificate view", e);
        }
    }

    @Override
    public int getItemCount() {
        return certificates.size();
    }

    public void updateData(List<Certificate> newCertificates) {
        this.certificates.clear();
        if (newCertificates != null) {
            this.certificates.addAll(newCertificates);
        }
        notifyDataSetChanged();
    }

    /**
     * ViewHolder for certificate items
     */
    static class CertificateViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardView;
        final TextView tvTitle;
        final TextView tvOrganization;
        final TextView tvDate;
        final TextView tvHours;
        final Chip chipStatus;

        CertificateViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvTitle = itemView.findViewById(R.id.tv_certificate_title);
            tvOrganization = itemView.findViewById(R.id.tv_organization_name);
            tvDate = itemView.findViewById(R.id.tv_issue_date);
            tvHours = itemView.findViewById(R.id.tv_hours);
            chipStatus = itemView.findViewById(R.id.chip_status);
        }
    }
} 