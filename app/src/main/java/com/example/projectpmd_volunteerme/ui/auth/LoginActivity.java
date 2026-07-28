package com.example.projectpmd_volunteerme.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectpmd_volunteerme.MainActivity;
import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.util.PasswordHasher;
import com.example.projectpmd_volunteerme.util.PreferenceManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Login activity for user authentication
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize UI components
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
        
        executorService = Executors.newSingleThreadExecutor();

        // Set up click listeners
        btnLogin.setOnClickListener(view -> attemptLogin());
        tvRegister.setOnClickListener(view -> navigateToRegister());
    }

    /**
     * Attempt to authenticate user with provided credentials
     */
    private void attemptLogin() {
        // Get email and password
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        
        // Validate input
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // For real authentication
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                User user = db.userDao().login(email, PasswordHasher.hash(password));
                
                if (user != null) {
                    // Update last login timestamp
                    db.userDao().updateLastLogin(user.getId());
                    
                    // If user is a volunteer, ensure they have a volunteer record
                    if (user.isVolunteer()) {
                        ensureVolunteerExists(user.getId());
                    }
                    
                    // Store user info in preferences
                    PreferenceManager prefManager = new PreferenceManager(this);
                    prefManager.saveUserLogin(user.getId(), user.getRole(), user.getEmail());
                    
                    runOnUiThread(() -> {
                        Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                        navigateToMainActivity(user.getId());
                    });
                } else {
                    runOnUiThread(() -> 
                        Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> 
                    Toast.makeText(LoginActivity.this, "Login error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        });
    }
    
    /**
     * Ensure that a volunteer record exists for the given user ID
     */
    private void ensureVolunteerExists(long userId) {
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync(userId);
                
                if (volunteer == null) {
                    // Create a new volunteer record
                    Volunteer newVolunteer = new Volunteer(userId);
                    db.volunteerDao().insert(newVolunteer);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Navigate to the registration screen
     */
    private void navigateToRegister() {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }

    /**
     * Navigate to main activity after successful login
     */
    private void navigateToMainActivity(long userId) {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
        finish(); // Close the login activity
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
} 