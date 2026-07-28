package com.example.projectpmd_volunteerme.ui.certificates;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.Certificate;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity for adding manual certificates
 */
public class AddManualCertificateActivity extends AppCompatActivity {
    private static final String TAG = "AddManualCertActivity";

    private long userId;
    private TextInputEditText etCertificateTitle;
    private TextInputEditText etDescription;
    private TextInputEditText etHours;
    private TextInputEditText etSkills;
    private TextInputEditText etOrganizationName;
    private TextInputEditText etDate;
    private TextInputEditText etSupervisorName;
    private TextInputEditText etSupervisorContact;
    private MaterialCheckBox cbSupervisorAccepted;
    private Button btnSubmit;
    private Button btnCancel;
    private Date selectedDate;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_add_manual_certificate);

            // Get user ID from intent
            userId = getIntent().getLongExtra("USER_ID", -1);
            if (userId == -1) {
                Log.e(TAG, "No user ID provided");
                Toast.makeText(this, "Error: User ID not found", Toast.LENGTH_SHORT).show();
                finish(); // Close if no user ID
                return;
            }

            executorService = Executors.newSingleThreadExecutor();

            // Initialize views
            initializeViews();
            
            // Set up click listeners
            setupDatePicker();
            setupButtonListeners();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing activity", e);
            Toast.makeText(this, "Error initializing form", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    private void initializeViews() {
        try {
            etCertificateTitle = findViewById(R.id.et_certificate_title);
            etDescription = findViewById(R.id.et_description);
            etHours = findViewById(R.id.et_hours);
            etSkills = findViewById(R.id.et_skills);
            etOrganizationName = findViewById(R.id.et_organization_name);
            etDate = findViewById(R.id.et_date);
            etSupervisorName = findViewById(R.id.et_supervisor_name);
            etSupervisorContact = findViewById(R.id.et_supervisor_contact);
            cbSupervisorAccepted = findViewById(R.id.cb_supervisor_accepted);
            btnSubmit = findViewById(R.id.btn_submit);
            btnCancel = findViewById(R.id.btn_cancel);
        } catch (Exception e) {
            Log.e(TAG, "Error finding views", e);
            throw e; // Let the calling method handle this
        }
    }
    
    private void setupButtonListeners() {
        btnSubmit.setOnClickListener(v -> submitCertificate());
        btnCancel.setOnClickListener(v -> finish());
    }

    /**
     * Set up date picker for selecting certificate issue date
     */
    private void setupDatePicker() {
        etDate.setFocusable(false);
        etDate.setClickable(true);
        
        etDate.setOnClickListener(v -> {
            try {
                MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                        .setTitleText("Select Date")
                        .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                        .build();

                datePicker.addOnPositiveButtonClickListener(selection -> {
                    selectedDate = new Date(selection);
                    etDate.setText(android.text.format.DateFormat.format("MMM dd, yyyy", selectedDate));
                });

                datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
            } catch (Exception e) {
                Log.e(TAG, "Error showing date picker", e);
                Toast.makeText(this, "Error displaying date picker", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Submit the certificate data
     */
    private void submitCertificate() {
        // Validate inputs
        if (!validateInputs()) {
            return;
        }

        // Get values from input fields
        String certificateTitle = etCertificateTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        int hours;
        try {
            hours = Integer.parseInt(etHours.getText().toString().trim());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Error parsing hours", e);
            etHours.setError("Please enter a valid number");
            return;
        }
        String skills = etSkills.getText().toString().trim();
        String orgName = etOrganizationName.getText().toString().trim();
        String supervisorName = etSupervisorName.getText().toString().trim();
        String supervisorContact = etSupervisorContact.getText().toString().trim();
        boolean supervisorAccepted = cbSupervisorAccepted.isChecked();

        // Save to database on background thread
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                
                // Get the volunteer ID
                Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync(userId);
                
                if (volunteer != null) {
                    // Create certificate with volunteer ID
                    Certificate certificate = new Certificate(
                            volunteer.getId(), // Use volunteer ID instead of user ID
                            certificateTitle,
                            description,
                            hours,
                            selectedDate,
                            skills,
                            orgName,
                            supervisorName,
                            supervisorContact,
                            supervisorAccepted
                    );
                    
                    // Insert certificate
                    long certificateId = db.certificateDao().insert(certificate);
                    
                    // Add XP points for the volunteer (10 points per manual certificate)
                    if (certificateId > 0) {
                        // Add XP points and hours to the volunteer
                        volunteer.addXpPoints(10);
                        volunteer.addHours(hours);
                        db.volunteerDao().update(volunteer);
                    }
    
                    // Update UI on main thread
                    runOnUiThread(() -> {
                        if (certificateId > 0) {
                            Toast.makeText(this, R.string.success_certificate, Toast.LENGTH_SHORT).show();
                            finish(); // Close activity on success
                        } else {
                            Toast.makeText(this, "Failed to create certificate", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        Log.e(TAG, "Volunteer profile not found for user ID: " + userId);
                        Toast.makeText(this, "Volunteer profile not found", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Error creating certificate", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error creating certificate: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    /**
     * Validate all input fields
     */
    private boolean validateInputs() {
        boolean isValid = true;

        try {
            // Validate certificate title
            if (etCertificateTitle.getText() == null || etCertificateTitle.getText().toString().trim().isEmpty()) {
                etCertificateTitle.setError("Certificate title is required");
                isValid = false;
            }

            // Validate hours
            if (etHours.getText() == null || etHours.getText().toString().trim().isEmpty()) {
                etHours.setError("Hours are required");
                isValid = false;
            } else {
                try {
                    int hours = Integer.parseInt(etHours.getText().toString().trim());
                    if (hours <= 0) {
                        etHours.setError("Hours must be greater than 0");
                        isValid = false;
                    }
                } catch (NumberFormatException e) {
                    etHours.setError("Please enter a valid number");
                    isValid = false;
                }
            }

            // Validate organization name
            if (etOrganizationName.getText() == null || etOrganizationName.getText().toString().trim().isEmpty()) {
                etOrganizationName.setError("Organization name is required");
                isValid = false;
            }

            // Validate date
            if (selectedDate == null) {
                etDate.setError("Date is required");
                isValid = false;
            }
            
            // Validate supervisor name
            if (etSupervisorName.getText() == null || etSupervisorName.getText().toString().trim().isEmpty()) {
                etSupervisorName.setError("Supervisor name is required");
                isValid = false;
            }
            
            // Validate supervisor contact
            if (etSupervisorContact.getText() == null || etSupervisorContact.getText().toString().trim().isEmpty()) {
                etSupervisorContact.setError("Supervisor contact is required");
                isValid = false;
            }
            
            // Validate supervisor acceptance
            if (!cbSupervisorAccepted.isChecked()) {
                Toast.makeText(this, "You must confirm your supervisor has approved this certificate", Toast.LENGTH_LONG).show();
                isValid = false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error validating inputs", e);
            Toast.makeText(this, "Error validating form", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        return isValid;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
} 