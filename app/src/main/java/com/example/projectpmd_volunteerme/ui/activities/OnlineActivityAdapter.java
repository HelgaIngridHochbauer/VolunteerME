package com.example.projectpmd_volunteerme.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.model.OnlineVolunteerActivity;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Adapter for displaying online volunteering activities
 */
public class OnlineActivityAdapter extends RecyclerView.Adapter<OnlineActivityAdapter.ViewHolder> {

    private List<OnlineVolunteerActivity> activities;
    private Context context;

    /**
     * Constructor
     */
    public OnlineActivityAdapter(Context context, List<OnlineVolunteerActivity> activities) {
        this.context = context;
        this.activities = activities;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_online_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OnlineVolunteerActivity activity = activities.get(position);
        
        holder.tvTitle.setText(activity.getTitle());
        holder.tvDescription.setText(activity.getSnippet());
        
        if (activity.getLocation() != null && !activity.getLocation().isEmpty()) {
            holder.tvLocation.setText(activity.getLocation());
            holder.tvLocation.setVisibility(View.VISIBLE);
        } else {
            holder.tvLocation.setVisibility(View.GONE);
        }
        
        holder.btnOpenLink.setOnClickListener(v -> {
            // Open link in browser
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(activity.getLink()));
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return activities != null ? activities.size() : 0;
    }
    
    /**
     * Update the adapter data
     */
    public void updateData(List<OnlineVolunteerActivity> newActivities) {
        this.activities = newActivities;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder for activity items
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDescription;
        TextView tvLocation;
        MaterialButton btnOpenLink;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_activity_title);
            tvDescription = itemView.findViewById(R.id.tv_activity_description);
            tvLocation = itemView.findViewById(R.id.tv_activity_location);
            btnOpenLink = itemView.findViewById(R.id.btn_open_link);
        }
    }
} 