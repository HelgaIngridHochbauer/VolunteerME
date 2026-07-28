package com.example.projectpmd_volunteerme.ui.organization;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.util.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fragment for organizations to manage their volunteering activities
 */
public class ManageActivitiesFragment extends Fragment {

    private RecyclerView rvActivities;
    private FloatingActionButton fabAddActivity;
    private ActivityAdapter activityAdapter;
    private AppDatabase db;
    private ExecutorService executorService;
    private long userId;
    private int organizationId;
    private PreferenceManager preferenceManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabase.getInstance(requireContext());
        executorService = Executors.newSingleThreadExecutor();
        preferenceManager = new PreferenceManager(requireContext());
        userId = preferenceManager.getUserId();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manage_activities, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        rvActivities = view.findViewById(R.id.rv_upcoming_activities);
        fabAddActivity = view.findViewById(R.id.fab_add_activity);

        // Set up RecyclerView
        activityAdapter = new ActivityAdapter(new ArrayList<>());
        rvActivities.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvActivities.setAdapter(activityAdapter);

        // Set up FAB click listener
        fabAddActivity.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditActivityActivity.class);
            intent.putExtra("ORGANIZATION_ID", organizationId);
            startActivity(intent);
        });

        // Load organization ID and activities
        loadOrganizationAndActivities();
    }

    private void loadOrganizationAndActivities() {
        executorService.execute(() -> {
            // Get organization ID
            Organization organization = db.organizationDao().getOrganizationByUserIdSync(userId);
            if (organization != null) {
                organizationId = organization.getId();
                
                // Load activities
                List<VolunteeringActivity> activities = db.volunteeringActivityDao().getActiveActivitiesByOrganizationSync(organizationId);
                requireActivity().runOnUiThread(() -> {
                    activityAdapter.updateActivities(activities);
                });
            }

        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOrganizationAndActivities();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }

    private static class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder> {
        private List<VolunteeringActivity> activities;

        public ActivityAdapter(List<VolunteeringActivity> activities) {
            this.activities = activities;
        }

        public void updateActivities(List<VolunteeringActivity> newActivities) {
            this.activities = newActivities;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_volunteering_activity, parent, false);
            return new ActivityViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
            VolunteeringActivity activity = activities.get(position);
            holder.bind(activity);
        }

        @Override
        public int getItemCount() {
            return activities.size();
        }

        static class ActivityViewHolder extends RecyclerView.ViewHolder {
            private final TextView tvTitle;
            private final TextView tvDate;
            private final TextView tvLocation;
            private final TextView tvHours;

            public ActivityViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_activity_name);
                tvDate = itemView.findViewById(R.id.tv_activity_date);
                tvLocation = itemView.findViewById(R.id.tv_activity_location);
                tvHours = itemView.findViewById(R.id.tv_activity_hours);
            }

            public void bind(VolunteeringActivity activity) {
                tvTitle.setText(activity.getName());
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                tvDate.setText(dateFormat.format(activity.getStartDate()));
                tvLocation.setText(activity.getLocation());
                tvHours.setText(activity.getHours() + " hours");
            }
        }
    }
} 