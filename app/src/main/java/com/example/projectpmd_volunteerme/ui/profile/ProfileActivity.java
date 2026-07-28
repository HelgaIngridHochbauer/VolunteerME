package com.example.projectpmd_volunteerme.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.ui.auth.LoginActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity to edit user profile information
 */
public class ProfileActivity extends AppCompatActivity {

    private int userId;
    private EditText etFullName;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etBio;
    private ImageView ivProfilePic;
    private Button btnSave;
    private Button btnCancel;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        executorService = Executors.newSingleThreadExecutor();
        
        // Get user ID from intent
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            finish();
            return;
        }
        
        // Initialize UI components
        initializeViews();
        
        // Load user profile data
        loadUserProfile();
        
        // Set up button listeners
        setupButtons();
    }
    
    private void initializeViews() {
        // Set up action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.profile_edit);
        }
        
        // Initialize views
        etFullName = findViewById(R.id.et_fullname);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etBio = findViewById(R.id.et_bio);
        ivProfilePic = findViewById(R.id.iv_profile_pic);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
    }
    
    private void loadUserProfile() {
        executorService.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            User user = db.userDao().getUserByIdSync(userId);
            
            if (user != null) {
                // Check if this is a volunteer user
                Volunteer volunteer = null;
                if (user.isVolunteer()) {
                    volunteer = db.volunteerDao().getVolunteerByUserIdSync(user.getId());
                }
                
                // Get organization if user is organization
                Organization organization = null;
                if (user.isOrganization()) {
                    organization = db.organizationDao().getOrganizationByUserIdSync(user.getId());
                }
                
                // Store volunteer/org reference to use in final block
                final Volunteer finalVolunteer = volunteer;
                final Organization finalOrganization = organization;
                
                runOnUiThread(() -> {
                    etFullName.setText(user.getFullName());
                    etEmail.setText(user.getEmail());
                    etPhone.setText(user.getPhone());
                    
                    // Set bio based on user type
                    if (finalVolunteer != null && finalVolunteer.getBio() != null) {
                        etBio.setText(finalVolunteer.getBio());
                    } else if (finalOrganization != null && finalOrganization.getDescription() != null) {
                        etBio.setText(finalOrganization.getDescription());
                    } else {
                        etBio.setText("");
                    }
                    
                    // Load profile picture if available
                    if (finalVolunteer != null && finalVolunteer.getProfilePicPath() != null 
                            && !finalVolunteer.getProfilePicPath().isEmpty()) {
                        // Glide.with(this).load(finalVolunteer.getProfilePicPath()).circleCrop().into(ivProfilePic);
                    }
                });
            }
        });
    }
    
    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveProfile());
        btnCancel.setOnClickListener(v -> finish());
    }
    
    private void saveProfile() {
        // Get updated values
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        
        // Validate inputs
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Update user profile in database
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                User user = db.userDao().getUserByIdSync(userId);
                
                if (user != null) {
                    // Update user information
                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setPhone(phone);
                    db.userDao().update(user);
                    
                    // Update volunteer or organization bio
                    if (user.isVolunteer()) {
                        Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync(user.getId());
                        if (volunteer != null) {
                            volunteer.setBio(bio);
                            db.volunteerDao().update(volunteer);
                        } else {
                            // Create volunteer if it doesn't exist
                            volunteer = new Volunteer(user.getId());
                            volunteer.setBio(bio);
                            db.volunteerDao().insert(volunteer);
                        }
                    } else if (user.isOrganization()) {
                        Organization organization = db.organizationDao().getOrganizationByUserIdSync(user.getId());
                        if (organization != null) {
                            organization.setDescription(bio);
                            db.organizationDao().update(organization);
                        }
                    }
                    
                    runOnUiThread(() -> {
                        Toast.makeText(ProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(ProfileActivity.this, 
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