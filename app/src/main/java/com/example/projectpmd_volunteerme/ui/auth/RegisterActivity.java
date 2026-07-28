package com.example.projectpmd_volunteerme.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectpmd_volunteerme.MainActivity;
import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.util.PasswordHasher;
import com.example.projectpmd_volunteerme.util.PreferenceManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Registration activity for new users
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmPassword;
    private RadioButton radioVolunteer;
    private RadioButton radioOrganization;
    private Button btnRegister;
    private ImageButton btnBack;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        // Initialize UI components
        etFullName = findViewById(R.id.et_fullname);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        radioVolunteer = findViewById(R.id.radio_volunteer);
        radioOrganization = findViewById(R.id.radio_organization);
        btnRegister = findViewById(R.id.btn_register);
        btnBack = findViewById(R.id.btn_back);
        
        // Set click listeners
        btnRegister.setOnClickListener(v -> attemptRegistration());
        btnBack.setOnClickListener(v -> finish());
        
        // Initialize executor service
        executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Attempt to register the user with the provided information
     */
    private void attemptRegistration() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        
        // Get selected role
        String role = radioVolunteer.isChecked() ? User.ROLE_VOLUNTEER : User.ROLE_ORGANIZATION;

        // Validate input fields
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate email format
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate password length
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if email already exists
        executorService.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            User existingUser = db.userDao().getUserByEmailSync(email);

            if (existingUser != null) {
                runOnUiThread(() -> {
                    Toast.makeText(RegisterActivity.this, "Email already registered", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            // Create new user
            User newUser = new User();
            newUser.setFullName(fullName);
            newUser.setEmail(email);
            newUser.setPhone(phone);
            newUser.setPassword(PasswordHasher.hash(password));
            newUser.setRole(role);
            newUser.setDateJoined(new Date());
            newUser.setLastLogin(new Date());

            // Insert new user
            long userId = db.userDao().insert(newUser);
            
            if (userId > 0) {
                // Based on the role, create a Volunteer or Organization record
                if (role.equals(User.ROLE_VOLUNTEER)) {
                    Volunteer volunteer = new Volunteer();
                    volunteer.setUserId((int) userId);
                    volunteer.setXpPoints(0);
                    volunteer.setTotalHours(0);
                    db.volunteerDao().insert(volunteer);
                } else if (role.equals(User.ROLE_ORGANIZATION)) {
                    Organization organization = new Organization();
                    organization.setUserId((int) userId);
                    organization.setName(fullName);
                    organization.setDescription("");
                    organization.setDateJoined(new Date());
                    db.organizationDao().insert(organization);
                }
            }

            long finalUserId = userId;
            runOnUiThread(() -> {
                if (userId > 0) {
                    Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                    
                    // Store user info in preferences
                    PreferenceManager prefManager = new PreferenceManager(this);
                    prefManager.saveUserLogin(finalUserId, role, email);
                    
                    // Navigate to main activity
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.putExtra("USER_ID", finalUserId);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
} 