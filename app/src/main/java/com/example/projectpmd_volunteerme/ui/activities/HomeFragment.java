package com.example.projectpmd_volunteerme.ui.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;
import com.example.projectpmd_volunteerme.util.PreferenceManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Home fragment showing dashboard with upcoming activities and stats
 */
public class HomeFragment extends Fragment {

    private long userId;
    private TextView tvUserName;
    private TextView tvUserXp;
    private TextView tvUpcomingTitle;
    private RecyclerView rvUpcomingActivities;
    private TextView tvNoActivities;
    private ProgressBar progressBamboo;
    private PreferenceManager preferenceManager;
    private AppDatabase db;
    private ExecutorService executorService;
    private VolunteeringActivityAdapter activityAdapter;
    private int volunteerId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize preference manager and database
        preferenceManager = new PreferenceManager(requireContext());
        db = AppDatabase.getInstance(requireContext());
        executorService = Executors.newSingleThreadExecutor();
        
        // Get the user ID from preferences or arguments
        userId = preferenceManager.getUserId();
        if (userId == -1 && getArguments() != null) {
            userId = getArguments().getLong("USER_ID", -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        // Initialize views
        tvUserName = view.findViewById(R.id.tv_user_name);
        tvUserXp = view.findViewById(R.id.tv_user_xp);
        tvUpcomingTitle = view.findViewById(R.id.tv_upcoming_title);
        rvUpcomingActivities = view.findViewById(R.id.rv_upcoming_activities);
        tvNoActivities = view.findViewById(R.id.tv_no_activities);
        progressBamboo = view.findViewById(R.id.progress_bamboo);
        
        // Set up RecyclerView
        rvUpcomingActivities.setLayoutManager(new LinearLayoutManager(getContext()));
        activityAdapter = new VolunteeringActivityAdapter(getContext(), new ArrayList<>(), (int)userId);
        rvUpcomingActivities.setAdapter(activityAdapter);
        
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Add animation to the bamboo decorations
        animateBambooDecorations(view);
        
        // Load user data
        loadUserData();
        
        // Load pinned activities
        loadPinnedActivities();
    }
    
    /**
     * Add subtle animations to bamboo decorations
     */
    private void animateBambooDecorations(View view) {
        try {
            ImageView bambooLeft = view.findViewById(R.id.iv_bamboo_left);
            ImageView bambooRight = view.findViewById(R.id.iv_bamboo_right);
            
            // Add subtle animations if needed
            if (bambooLeft != null) {
                bambooLeft.animate().translationY(5f).setDuration(2000).withEndAction(() ->
                    bambooLeft.animate().translationY(-5f).setDuration(2000).withEndAction(() ->
                        animateBambooDecorations(view)
                    )
                ).start();
            }
            
            if (bambooRight != null) {
                bambooRight.animate().translationY(-5f).setDuration(2000).withEndAction(() ->
                    bambooRight.animate().translationY(5f).setDuration(2000)
                ).start();
            }
        } catch (Exception e) {
            // Ignore animation errors
        }
    }
    
    /**
     * Load user data from preferences or database
     */
    private void loadUserData() {
        tvUserName.setText(getString(R.string.welcome) + ", " + fallbackUserName());

        executorService.execute(() -> {
            User user = db.userDao().getUserByIdSync(userId);
            Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync((int) userId);

            if (volunteer != null) {
                volunteerId = volunteer.getId();
            }

            if (!isAdded()) {
                return;
            }

            requireActivity().runOnUiThread(() -> {
                String displayName = (user != null && user.getFullName() != null && !user.getFullName().isEmpty())
                        ? user.getFullName()
                        : fallbackUserName();
                tvUserName.setText(getString(R.string.welcome) + ", " + displayName);

                if (volunteer != null) {
                    tvUserXp.setText(getString(R.string.profile_xp) + ": " + volunteer.getBambooLevel());
                    progressBamboo.setProgress(volunteer.getXpPoints() % 100);
                    loadPinnedActivities();
                } else {
                    tvUserXp.setText("");
                    progressBamboo.setProgress(0);
                }
            });
        });
    }

    /**
     * Derives a display name from the stored email when the profile has no full name.
     */
    private String fallbackUserName() {
        String email = preferenceManager.getUserEmail();
        if (email == null || email.isEmpty()) {
            return "Volunteer";
        }
        return email.split("@")[0];
    }
    
    /**
     * Load pinned activities from database
     */
    private void loadPinnedActivities() {
        if (volunteerId > 0) {
            // Update title to show these are pinned activities
            tvUpcomingTitle.setText("Pinned Activities");
            
            // Observe pinned activities
            db.pinnedActivityDao().getPinnedVolunteeringActivities(volunteerId)
                .observe(getViewLifecycleOwner(), activities -> {
                    if (activities != null && !activities.isEmpty()) {
                        tvNoActivities.setVisibility(View.GONE);
                        rvUpcomingActivities.setVisibility(View.VISIBLE);
                        activityAdapter.updateData(activities);
                    } else {
                        tvNoActivities.setVisibility(View.VISIBLE);
                        rvUpcomingActivities.setVisibility(View.GONE);
                        tvNoActivities.setText("No pinned activities yet. Pin activities from the Explore page to see them here!");
                    }
                });
        } else {
            // User is not a volunteer, show appropriate message
            tvNoActivities.setVisibility(View.VISIBLE);
            rvUpcomingActivities.setVisibility(View.GONE);
            tvNoActivities.setText("This section is for volunteers to track their pinned activities.");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
} 