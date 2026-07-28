package com.example.projectpmd_volunteerme.ui.profile;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView backButton;
    private TextInputEditText etFullName, etEmail, etPhone, etBio;
    private Button btnSave, btnCancel;
    private AppDatabase db;
    private ExecutorService executorService;
    private long userId;
    private User currentUser;
    private Volunteer currentVolunteer;
    private Organization currentOrganization;
    private boolean isVolunteer = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize database and executor
        db = AppDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();

        // Get user ID from intent
        userId = getIntent().getLongExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initViews();
        
        // Set up click listeners
        setupClickListeners();
        
        // Load user data
        loadUserData();
    }

    private void initViews() {
        backButton = findViewById(R.id.iv_back);
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etBio = findViewById(R.id.et_bio);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        
        btnCancel.setOnClickListener(v -> finish());
        
        btnSave.setOnClickListener(v -> saveUserData());
    }

    private void loadUserData() {
        executorService.execute(() -> {
            // Get user data
            currentUser = db.userDao().getUserByIdSync(userId);
            
            if (currentUser != null) {
                // Check if user is volunteer or organization
                currentVolunteer = db.volunteerDao().getVolunteerByUserIdSync(userId);
                if (currentVolunteer == null) {
                    currentOrganization = db.organizationDao().getOrganizationByUserIdSync(userId);
                    isVolunteer = false;
                }
                
                runOnUiThread(() -> {
                    etFullName.setText(currentUser.getFullName());
                    etEmail.setText(currentUser.getEmail());
                    etPhone.setText(currentUser.getPhone());
                    
                    // Set bio based on user type
                    if (isVolunteer && currentVolunteer != null) {
                        etBio.setText(currentVolunteer.getBio());
                    } else if (!isVolunteer && currentOrganization != null) {
                        etBio.setText(currentOrganization.getDescription());
                    }
                });
            }
        });
    }

    private void saveUserData() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        
        // Validate inputs
        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Update user data
        executorService.execute(() -> {
            if (currentUser != null) {
                // Update user fields
                currentUser.setFullName(fullName);
                currentUser.setEmail(email);
                currentUser.setPhone(phone);
                
                // Update user in database
                db.userDao().update(currentUser);
                
                // Update volunteer or organization bio
                if (isVolunteer && currentVolunteer != null) {
                    currentVolunteer.setBio(bio);
                    db.volunteerDao().update(currentVolunteer);
                } else if (!isVolunteer && currentOrganization != null) {
                    currentOrganization.setDescription(bio);
                    db.organizationDao().update(currentOrganization);
                }
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
} 