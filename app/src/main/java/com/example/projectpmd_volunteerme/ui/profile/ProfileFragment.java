package com.example.projectpmd_volunteerme.ui.profile;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.ui.auth.LoginActivity;
import com.example.projectpmd_volunteerme.util.PreferenceManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fragment to display user profile information
 */
public class ProfileFragment extends Fragment {

    private long userId;
    private TextView tvFullName, tvEmail, tvPhone, tvRole, tvBio;
    private TextView tvXp, tvHours, tvActivities, tvNextLevel;
    private ProgressBar progressXp;
    private Button btnEditProfile, btnLogout;
    private AppDatabase db;
    private ExecutorService executorService;
    private PreferenceManager preferenceManager;
    
    // Bamboo growth animation views
    private ImageView bambooStage1, bambooStage2, bambooStage3, bambooStage4;
    private ImageView pandaMascot;
    private TextView tvBambooLevel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Get the user ID from arguments
        if (getArguments() != null) {
            userId = getArguments().getLong("USER_ID", -1);
        }
        
        // Initialize the database and executor
        db = AppDatabase.getInstance(requireContext());
        executorService = Executors.newSingleThreadExecutor();
        preferenceManager = new PreferenceManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // If userId is -1, get it from preferences
        if (userId == -1) {
            userId = preferenceManager.getUserId();
        }

        // Initialize views
        initViews(view);
        
        // Set up buttons
        setupButtons();

        // Load user data
        if (userId != -1) {
            loadUserData();
        } else {
            // Use test data for development/preview
            loadTestProfileData();
        }
    }

    private void initViews(View view) {
        tvFullName = view.findViewById(R.id.tv_full_name);
        tvEmail = view.findViewById(R.id.tv_email);
        tvPhone = view.findViewById(R.id.tv_phone);
        tvRole = view.findViewById(R.id.tv_role_label);
        tvBio = view.findViewById(R.id.tv_bio);
        
        tvXp = view.findViewById(R.id.tv_xp);
        tvHours = view.findViewById(R.id.tv_hours);
        tvActivities = view.findViewById(R.id.tv_activities);
        tvNextLevel = view.findViewById(R.id.tv_next_level);
        progressXp = view.findViewById(R.id.progress_xp);
        
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        btnLogout = view.findViewById(R.id.btn_logout);
        
        // Initialize bamboo growth views
        bambooStage1 = view.findViewById(R.id.iv_bamboo_stage1);
        bambooStage2 = view.findViewById(R.id.iv_bamboo_stage2);
        bambooStage3 = view.findViewById(R.id.iv_bamboo_stage3);
        bambooStage4 = view.findViewById(R.id.iv_bamboo_stage4);
        pandaMascot = view.findViewById(R.id.iv_panda_mascot);
        tvBambooLevel = view.findViewById(R.id.tv_bamboo_level);
    }

    /**
     * Set up button click listeners
     */
    private void setupButtons() {
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
        
        btnLogout.setOnClickListener(v -> {
            // Clear saved data
            preferenceManager.clearUserData();
            
            // Navigate to login screen
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    /**
     * Load user from database
     */
    private void loadUserData() {
        executorService.execute(() -> {
            // Get user data
            User user = db.userDao().getUserByIdSync(userId);
            
            if (user != null) {
                // Check if user is volunteer or organization
                Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync(userId);
                Organization organization = null;
                
                if (volunteer == null) {
                    organization = db.organizationDao().getOrganizationByUserIdSync(userId);
                }
                
                // UI must be updated on main thread
                final Volunteer finalVolunteer = volunteer;
                final Organization finalOrganization = organization;
                
                requireActivity().runOnUiThread(() -> {
                    // Set basic user info
                    tvFullName.setText(user.getFullName());
                    tvEmail.setText(user.getEmail());
                    tvPhone.setText(user.getPhone());
                    
                    // Handle different user types
                    if (finalVolunteer != null) {
                        tvRole.setText("Volunteer");
                        tvBio.setText(finalVolunteer.getBio());
                        
                        // Set volunteer stats
                        tvXp.setText(String.valueOf(finalVolunteer.getXpPoints()));
                        tvHours.setText(String.valueOf(finalVolunteer.getTotalHours()));
                        tvActivities.setText(String.valueOf(finalVolunteer.getCompletedActivities()));
                        
                        // Set progress bar
                        int currentXp = finalVolunteer.getXpPoints() % 100;
                        progressXp.setProgress(currentXp);
                        tvNextLevel.setText(currentXp + "/100 XP to next level");
                        
                        // Set bamboo level and update bamboo animation
                        int bambooLevel = finalVolunteer.getXpPoints() / 100 + 1; // Level starts at 1
                        updateBambooAnimation(bambooLevel);
                    } else if (finalOrganization != null) {
                        tvRole.setText("Organization");
                        tvBio.setText(finalOrganization.getDescription());
                        
                        // Hide stats for organizations
                        View bambooCard = requireView().findViewById(R.id.card_bamboo_growth);
                        bambooCard.setVisibility(View.GONE);
                        
                        // Hide bamboo animation for organizations
                        View bambooAnimationCard = requireView().findViewById(R.id.card_bamboo_animation);
                        bambooAnimationCard.setVisibility(View.GONE);
                    }
                });
            }
        });
    }

    /**
     * Load test profile data for development
     */
    private void loadTestProfileData() {
        // Create a test user for preview
        User testUser = new User();
        testUser.setFullName("John Doe");
        testUser.setEmail("john.doe@example.com");
        testUser.setPhone("+1 234 567 890");
        
        // Set the data
        tvFullName.setText(testUser.getFullName());
        tvEmail.setText(testUser.getEmail());
        tvPhone.setText(testUser.getPhone());
        
        tvRole.setText("Volunteer");
        tvBio.setText("This is a test bio for preview purposes. Edit your bio to tell others about yourself!");
        
        // Set test stats
        tvXp.setText("250");
        tvHours.setText("32");
        tvActivities.setText("5");
        
        // Set progress
        progressXp.setProgress(45);
        tvNextLevel.setText("45/100 XP to next level");
        
        // Set test bamboo level (level 3)
        updateBambooAnimation(3);
    }
    
    /**
     * Update the bamboo animation based on level
     * @param level The bamboo level (1-5)
     */
    private void updateBambooAnimation(int level) {
        // Set the level text
        tvBambooLevel.setText(String.valueOf(level));
        
        // Reset all visibilities
        bambooStage1.setVisibility(View.GONE);
        bambooStage2.setVisibility(View.GONE);
        bambooStage3.setVisibility(View.GONE);
        bambooStage4.setVisibility(View.GONE);
        pandaMascot.setVisibility(View.GONE);
        
        // Show appropriate bamboo stage based on level
        switch (level) {
            case 1:
                bambooStage1.setVisibility(View.VISIBLE);
                animateBamboo(bambooStage1);
                break;
            case 2:
                bambooStage2.setVisibility(View.VISIBLE);
                animateBamboo(bambooStage2);
                break;
            case 3:
                bambooStage3.setVisibility(View.VISIBLE);
                animateBamboo(bambooStage3);
                break;
            case 4:
            case 5:
                bambooStage4.setVisibility(View.VISIBLE);
                animateBamboo(bambooStage4);
                
                // Show panda at max level
                if (level >= 5) {
                    pandaMascot.setVisibility(View.VISIBLE);
                    animatePanda();
                }
                break;
        }
    }
    
    /**
     * Add subtle animation to bamboo plant
     */
    private void animateBamboo(ImageView bambooView) {
        bambooView.animate()
                .translationX(5f)
                .setDuration(3000)
                .withEndAction(() -> bambooView.animate()
                        .translationX(-5f)
                        .setDuration(3000)
                        .withEndAction(() -> animateBamboo(bambooView))
                ).start();
    }
    
    /**
     * Animate the panda mascot
     */
    private void animatePanda() {
        pandaMascot.animate()
                .scaleX(1.1f)
                .scaleY(1.1f)
                .setDuration(1000)
                .withEndAction(() -> pandaMascot.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(1000)
                        .withEndAction(this::animatePanda)
                ).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh user data when returning to the fragment
        if (userId != -1) {
            loadUserData();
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