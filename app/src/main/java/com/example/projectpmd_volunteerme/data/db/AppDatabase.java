package com.example.projectpmd_volunteerme.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.projectpmd_volunteerme.data.dao.ActivityDao;
import com.example.projectpmd_volunteerme.data.dao.CertificateDao;
import com.example.projectpmd_volunteerme.data.dao.OrganizationDao;
import com.example.projectpmd_volunteerme.data.dao.PinnedActivityDao;
import com.example.projectpmd_volunteerme.data.dao.UserActivityDao;
import com.example.projectpmd_volunteerme.data.dao.UserDao;
import com.example.projectpmd_volunteerme.data.dao.VolunteerDao;
import com.example.projectpmd_volunteerme.data.dao.VolunteeringActivityDao;
import com.example.projectpmd_volunteerme.data.model.Activity;
import com.example.projectpmd_volunteerme.data.model.Certificate;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.data.model.PinnedActivity;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.UserActivity;
import com.example.projectpmd_volunteerme.data.model.Volunteer;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;

/**
 * Main database class for the application
 */
@Database(
    entities = {
        User.class,
        Volunteer.class,
        Organization.class,
        Activity.class,
        VolunteeringActivity.class,
        UserActivity.class,
        Certificate.class,
        PinnedActivity.class
    },
    version = 1,
    exportSchema = false
)
@TypeConverters({DateConverter.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "volunteer_me_db";
    private static AppDatabase instance;

    // Define DAOs
    public abstract UserDao userDao();
    public abstract OrganizationDao organizationDao();
    public abstract VolunteeringActivityDao volunteeringActivityDao();
    public abstract UserActivityDao userActivityDao();
    public abstract CertificateDao certificateDao();
    public abstract VolunteerDao volunteerDao();
    public abstract ActivityDao activityDao();
    public abstract PinnedActivityDao pinnedActivityDao();

    /**
     * Get database instance (singleton pattern)
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            // Force database recreation and seed data
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    DATABASE_NAME)
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
            
            // Seed the database
            DataSeeder seeder = new DataSeeder(context.getApplicationContext());
            seeder.seedDatabase();
        }
        return instance;
    }
} 
