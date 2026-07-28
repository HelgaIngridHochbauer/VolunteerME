package com.example.projectpmd_volunteerme.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.data.model.PinnedActivity;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VolunteeringActivityAdapter extends RecyclerView.Adapter<VolunteeringActivityAdapter.ActivityViewHolder> {
    private List<VolunteeringActivity> activities;
    private Context context;
    private int userId;
    private boolean isVolunteer;
    private int volunteerId;
    private ExecutorService executorService;

    public VolunteeringActivityAdapter(Context context, List<VolunteeringActivity> activities, int userId) {
        this.context = context;
        this.activities = activities;
        this.userId = userId;
        this.executorService = Executors.newSingleThreadExecutor();
        checkUserType();
    }

    private void checkUserType() {
        executorService.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context);
            Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync(userId);
            isVolunteer = volunteer != null;
            if (isVolunteer) {
                volunteerId = volunteer.getId();
            }
        });
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_volunteering_activity, parent, false);
        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        VolunteeringActivity activity = activities.get(position);
        holder.bind(activity);
    }

    @Override
    public int getItemCount() {
        return activities != null ? activities.size() : 0;
    }

    public void updateData(List<VolunteeringActivity> newActivities) {
        this.activities = newActivities;
        notifyDataSetChanged();
    }

    class ActivityViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvOrganization;
        private TextView tvDate;
        private TextView tvLocation;
        private TextView tvHours;
        private ImageButton btnPin;

        ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_activity_name);
            tvOrganization = itemView.findViewById(R.id.tv_activity_organization);
            tvDate = itemView.findViewById(R.id.tv_activity_date);
            tvLocation = itemView.findViewById(R.id.tv_activity_location);
            tvHours = itemView.findViewById(R.id.tv_activity_hours);
            btnPin = itemView.findViewById(R.id.btn_pin);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    VolunteeringActivity activity = activities.get(position);
                    Intent intent = new Intent(context, VolunteeringDetailsActivity.class);
                    intent.putExtra("ACTIVITY_ID", activity.getId());
                    intent.putExtra("USER_ID", userId);
                    context.startActivity(intent);
                }
            });

            btnPin.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    VolunteeringActivity activity = activities.get(position);
                    pinActivity(activity);
                }
            });
        }

        void bind(VolunteeringActivity activity) {
            tvTitle.setText(activity.getName());
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            tvDate.setText(dateFormat.format(activity.getStartDate()));
            
            tvLocation.setText(activity.getLocation());
            tvHours.setText(activity.getHours() + " hours");
            
            // Show pin button only for volunteers
            btnPin.setVisibility(isVolunteer ? View.VISIBLE : View.GONE);
            
            // Check if activity is already pinned
            if (isVolunteer) {
                executorService.execute(() -> {
                    AppDatabase db = AppDatabase.getInstance(context);
                    PinnedActivity pinnedActivity = db.pinnedActivityDao().getPinnedActivitySync(volunteerId, activity.getId());
                    ((android.app.Activity) context).runOnUiThread(() -> {
                        btnPin.setImageResource(pinnedActivity != null ? 
                            android.R.drawable.ic_menu_save : 
                            android.R.drawable.ic_menu_save);
                        btnPin.setTag(pinnedActivity != null);
                    });
                });
            }
            
            // Load organization name from database
            AppDatabase db = AppDatabase.getInstance(context);
            db.organizationDao().getOrganizationById(activity.getOrganizationId())
                .observeForever(organization -> {
                    if (organization != null) {
                        tvOrganization.setText(organization.getName());
                    }
                });
        }

        private void pinActivity(VolunteeringActivity activity) {
            if (!isVolunteer) return;

            executorService.execute(() -> {
                AppDatabase db = AppDatabase.getInstance(context);
                PinnedActivity existingPin = db.pinnedActivityDao().getPinnedActivitySync(volunteerId, activity.getId());
                
                if (existingPin != null) {
                    // Unpin activity
                    db.pinnedActivityDao().delete(existingPin);
                    ((android.app.Activity) context).runOnUiThread(() -> {
                        btnPin.setImageResource(android.R.drawable.ic_menu_save);
                        btnPin.setTag(false);
                        Toast.makeText(context, "Activity unpinned", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    // Pin activity
                    PinnedActivity pinnedActivity = new PinnedActivity();
                    pinnedActivity.setVolunteerId(volunteerId);
                    pinnedActivity.setActivityId(activity.getId());
                    db.pinnedActivityDao().insert(pinnedActivity);
                    ((android.app.Activity) context).runOnUiThread(() -> {
                        btnPin.setImageResource(android.R.drawable.ic_menu_save);
                        btnPin.setTag(true);
                        Toast.makeText(context, "Activity pinned to home page", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        }
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        if (executorService != null) {
            executorService.shutdown();
        }
    }
} 