package com.example.projectpmd_volunteerme.ui.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.UserSeeder;

public class SeedUserActivity extends AppCompatActivity {
    private UserSeeder userSeeder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seed_user);

        userSeeder = new UserSeeder(this);

        Button btnSeedUser = findViewById(R.id.btn_seed_user);
        btnSeedUser.setOnClickListener(v -> {
            userSeeder.seedUserWithCertificates();
            Toast.makeText(this, "User seeding started", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userSeeder != null) {
            userSeeder.shutdown();
        }
    }
} 