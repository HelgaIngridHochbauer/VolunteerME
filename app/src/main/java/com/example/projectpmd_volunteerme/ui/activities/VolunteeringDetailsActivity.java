package com.example.projectpmd_volunteerme.ui.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.UserActivity;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity to show details of a volunteering activity and allow users to apply
 */
public class VolunteeringDetailsActivity extends AppCompatActivity {

    private int activityId;
    private int userId;
    private ImageView ivActivityImage;
    private TextView tvActivityName;
    private TextView tvOrganization;
    private TextView tvDate;
    private TextView tvLocation;
    private TextView tvDescription;
    private TextView tvHours;
    private TextView tvSkills;
    private Button btnApply;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_volunteering_details);
        
        executorService = Executors.newSingleThreadExecutor();
        
        // Get IDs from intent
        activityId = getIntent().getIntExtra("ACTIVITY_ID", -1);
        userId = getIntent().getIntExtra("USER_ID", -1);
        
        if (activityId == -1) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize UI components
        initializeViews();
        
        // Load activity details
        loadActivityDetails();
        
        // Set up apply button
        setupApplyButton();
    }
    
    private void initializeViews() {
        // Set up action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.activity_details);
        }
        
        // Initialize views
        ivActivityImage = findViewById(R.id.iv_activity_image);
        tvActivityName = findViewById(R.id.tv_activity_name);
        tvOrganization = findViewById(R.id.tv_activity_organization);
        tvDate = findViewById(R.id.tv_activity_date);
        tvLocation = findViewById(R.id.tv_activity_location);
        tvDescription = findViewById(R.id.tv_activity_description);
        tvHours = findViewById(R.id.tv_activity_hours);
        tvSkills = findViewById(R.id.tv_activity_skills);
        btnApply = findViewById(R.id.btn_apply);
    }
    
    private void loadActivityDetails() {
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        
        // Observe activity data
        LiveData<VolunteeringActivity> activityLiveData = db.volunteeringActivityDao().getActivityById(activityId);
        
        activityLiveData.observe(this, activity -> {
            if (activity != null) {
                updateUI(activity);
                
                // Check if user has already applied
                if (userId != -1) {
                    checkUserApplication(userId, activityId);
                }
            }
        });
    }
    
    private void updateUI(VolunteeringActivity activity) {
        // Set activity details
        tvActivityName.setText(activity.getName());
        tvDescription.setText(activity.getDescription());
        tvLocation.setText(activity.getLocation());
        tvHours.setText(getString(R.string.activity_hours) + ": " + activity.getHours());
        tvSkills.setText(activity.getSkillsGained());
        
        // Format dates
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String date = dateFormat.format(activity.getStartDate());
        if (activity.getEndDate() != null) {
            date += " - " + dateFormat.format(activity.getEndDate());
        }
        tvDate.setText(date);
        
        // Load organization name
        loadOrganizationName(activity.getOrganizationId());
        
        // Load image if available
        if (activity.getImagePath() != null && !activity.getImagePath().isEmpty()) {
            // Use Glide to load image
            // Glide.with(this).load(activity.getImagePath()).into(ivActivityImage);
        }
    }
    
    private void loadOrganizationName(int organizationId) {
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        
        db.organizationDao().getOrganizationById(organizationId).observe(this, organization -> {
            if (organization != null) {
                tvOrganization.setText(organization.getName());
            }
        });
    }
    
    private void checkUserApplication(int userId, int activityId) {
        executorService.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            UserActivity userActivity = db.userActivityDao().getUserActivityByUserAndActivity(userId, activityId);
            
            runOnUiThread(() -> {
                if (userActivity != null) {
                    // User has already applied/joined
                    btnApply.setText(R.string.activity_applied);
                    btnApply.setEnabled(false);
                }
            });
        });
    }
    
    private void setupApplyButton() {
        btnApply.setOnClickListener(v -> {
            if (userId != -1) {
                applyForActivity();
            } else {
                Toast.makeText(this, "Please login to apply", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void applyForActivity() {
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                UserActivity userActivity = new UserActivity(userId, activityId);
                long id = db.userActivityDao().insert(userActivity);
                
                runOnUiThread(() -> {
                    if (id > 0) {
                        Toast.makeText(VolunteeringDetailsActivity.this, 
                                "Successfully applied", Toast.LENGTH_SHORT).show();
                        btnApply.setText(R.string.activity_applied);
                        btnApply.setEnabled(false);
                    } else {
                        Toast.makeText(VolunteeringDetailsActivity.this, 
                                R.string.error_generic, Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(VolunteeringDetailsActivity.this, 
                        R.string.error_generic, Toast.LENGTH_SHORT).show());
                e.printStackTrace();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
} 