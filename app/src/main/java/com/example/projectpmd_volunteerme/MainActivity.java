package com.example.projectpmd_volunteerme;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.ui.activities.ExploreFragment;
import com.example.projectpmd_volunteerme.ui.activities.HomeFragment;
import com.example.projectpmd_volunteerme.ui.auth.LoginActivity;
import com.example.projectpmd_volunteerme.ui.certificates.CertificatesFragment;
import com.example.projectpmd_volunteerme.ui.organization.ManageActivitiesFragment;
import com.example.projectpmd_volunteerme.ui.profile.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private long currentUserId;
    private BottomNavigationView bottomNav;
    private ExecutorService executorService;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        executorService = Executors.newSingleThreadExecutor();
        
        // Get the current user ID from intent
        currentUserId = getIntent().getLongExtra("USER_ID", -1);
        
        bottomNav = findViewById(R.id.bottom_navigation);
        
        // Load the current user
        loadUser();
    }
    
    /**
     * Load the current user and set up the navigation
     */
    private void loadUser() {
        if (currentUserId <= 0) {
            // Handle invalid user ID
            Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // For testing, create test users based on the ID
        if (currentUserId == 1) {
            // Test volunteer user
            currentUser = createTestVolunteerUser();
            setupVolunteerNavigation();
            // Set the default fragment
            loadFragment(new HomeFragment());
        } else if (currentUserId == 2) {
            // Test organization user
            currentUser = createTestOrganizationUser();
            setupOrganizationNavigation();
            // Set the default fragment
            loadFragment(new ProfileFragment());
        } else {
            // For real users, load from database
            executorService.execute(() -> {
                try {
                    AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                    User user = db.userDao().getUserByIdSync(currentUserId);
                    
                    runOnUiThread(() -> {
                        if (user != null) {
                            currentUser = user;
                            if (user.isVolunteer()) {
                                setupVolunteerNavigation();
                                loadFragment(new HomeFragment());
                            } else if (user.isOrganization()) {
                                setupOrganizationNavigation();
                                loadFragment(new ProfileFragment());
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Error loading user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            });
        }
    }
    
    /**
     * Create a test volunteer user
     */
    private User createTestVolunteerUser() {
        // Create the base User object
        User user = new User();
        user.setId(1);
        user.setEmail("volunteer@test.com");
        user.setFullName("Test Volunteer");
        user.setPhone("123-456-7890");
        user.setRole(User.ROLE_VOLUNTEER);
        
        // Create a Volunteer record for this user
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            
            // Check if volunteer exists
            Volunteer volunteer = db.volunteerDao().getVolunteerByUserIdSync(user.getId());
            
            // Create volunteer profile if it doesn't exist
            if (volunteer == null) {
                volunteer = new Volunteer(user.getId());
                volunteer.setBio("I am a volunteer interested in environmental conservation.");
                volunteer.setXpPoints(250); // Level 2 bamboo
                volunteer.setTotalHours(45);
                db.volunteerDao().insert(volunteer);
            }
        });
        executor.shutdown();
        
        return user;
    }
    
    /**
     * Create a test organization user
     */
    private User createTestOrganizationUser() {
        // Create the base User object
        User user = new User();
        user.setId(2);
        user.setEmail("org@test.com");
        user.setFullName("Green Earth Organization");
        user.setPhone("987-654-3210");
        user.setRole(User.ROLE_ORGANIZATION);
        
        // Create an Organization record for this user
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            
            // Check if organization exists
            Organization organization = db.organizationDao().getOrganizationByUserIdSync(user.getId());
            
            // Create organization profile if it doesn't exist
            if (organization == null) {
                organization = new Organization(user.getId(), "Green Earth Organization", "123 Main St");
                organization.setDescription("We are dedicated to environmental conservation projects.");
                db.organizationDao().insert(organization);
            }
        });
        executor.shutdown();
        
        return user;
    }
    
    /**
     * Set up navigation for volunteer users
     */
    private void setupVolunteerNavigation() {
        // Show menu items for volunteers
        bottomNav.getMenu().clear();
        bottomNav.inflateMenu(R.menu.bottom_nav_menu_volunteer);
        
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_explore) {
                selectedFragment = new ExploreFragment();
            } else if (itemId == R.id.nav_certificates) {
                selectedFragment = new CertificatesFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }
            
            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            
            return false;
        });
    }
    
    /**
     * Set up navigation for organization users
     */
    private void setupOrganizationNavigation() {
        // Show menu items for organizations
        bottomNav.getMenu().clear();
        bottomNav.inflateMenu(R.menu.bottom_nav_menu_organization);
        
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_manage_activities) {
                selectedFragment = new ManageActivitiesFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }
            
            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            
            return false;
        });
    }
    
    /**
     * Load a fragment into the container
     */
    private void loadFragment(Fragment fragment) {
        // Pass the user ID to the fragment if arguments not already set
        if (fragment.getArguments() == null) {
            Bundle args = new Bundle();
            args.putLong("USER_ID", currentUserId);
            fragment.setArguments(args);
        }
        
        // Replace the fragment
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}