package com.example.projectpmd_volunteerme.ui.organization;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditActivityActivity extends AppCompatActivity {
    private TextInputEditText etTitle, etDescription, etDate, etTime, etLocation, etSkills, etMaxVolunteers, etHours;
    private Button btnSave;
    private AppDatabase db;
    private ExecutorService executorService;
    private int organizationId;
    private Calendar selectedDate;
    private Calendar selectedTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_activity);

        // Initialize database and executor
        db = AppDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor();

        // Get organization ID from intent
        organizationId = getIntent().getIntExtra("ORGANIZATION_ID", -1);
        if (organizationId == -1) {
            Toast.makeText(this, "Organization not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initViews();
        
        // Set up date and time pickers
        setupDateTimePickers();
        
        // Set up save button
        btnSave.setOnClickListener(v -> saveActivity());
    }

    private void initViews() {
        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        etDate = findViewById(R.id.et_date);
        etTime = findViewById(R.id.et_time);
        etLocation = findViewById(R.id.et_location);
        etSkills = findViewById(R.id.et_skills);
        etMaxVolunteers = findViewById(R.id.et_max_volunteers);
        etHours = findViewById(R.id.et_hours);
        btnSave = findViewById(R.id.btn_save);
    }

    private void setupDateTimePickers() {
        selectedDate = Calendar.getInstance();
        selectedTime = Calendar.getInstance();

        etDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    etDate.setText(new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                            .format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });

        etTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedTime.set(Calendar.MINUTE, minute);
                    etTime.setText(new SimpleDateFormat("hh:mm a", Locale.getDefault())
                            .format(selectedTime.getTime()));
                },
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE),
                false
            );
            timePickerDialog.show();
        });
    }

    private void saveActivity() {
        // Get input values
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String skills = etSkills.getText().toString().trim();
        String maxVolunteersStr = etMaxVolunteers.getText().toString().trim();
        String hoursStr = etHours.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || 
            TextUtils.isEmpty(location) || TextUtils.isEmpty(skills) || 
            TextUtils.isEmpty(maxVolunteersStr) || TextUtils.isEmpty(hoursStr) ||
            etDate.getText().toString().isEmpty() || etTime.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int maxVolunteers;
        int hours;
        try {
            maxVolunteers = Integer.parseInt(maxVolunteersStr);
            hours = Integer.parseInt(hoursStr);
            if (maxVolunteers <= 0) {
                Toast.makeText(this, "Maximum volunteers must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }
            if (hours <= 0) {
                Toast.makeText(this, "Hours must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create activity object
        VolunteeringActivity activity = new VolunteeringActivity();
        activity.setOrganizationId(organizationId);
        activity.setName(title);
        activity.setDescription(description);
        activity.setStartDate(selectedDate.getTime());
        activity.setEndDate(selectedDate.getTime()); // For now, end date is same as start date
        activity.setLocation(location);
        activity.setSkillsGained(skills);
        activity.setMaxVolunteers(maxVolunteers);
        activity.setHours(hours);
        activity.setActive(true);

        // Save to database
        executorService.execute(() -> {
            db.volunteeringActivityDao().insert(activity);
            runOnUiThread(() -> {
                Toast.makeText(this, "Activity saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            });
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