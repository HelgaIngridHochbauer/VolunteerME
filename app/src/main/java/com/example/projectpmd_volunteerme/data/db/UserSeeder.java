package com.example.projectpmd_volunteerme.data.db;

import android.content.Context;
import android.util.Log;

import com.example.projectpmd_volunteerme.data.model.Certificate;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserSeeder {
    private static final String TAG = "UserSeeder";
    private final AppDatabase db;
    private final ExecutorService executorService;
    private final SimpleDateFormat dateFormat;
    private final Random random;

    public UserSeeder(Context context) {
        this.db = AppDatabase.getInstance(context);
        this.executorService = Executors.newSingleThreadExecutor();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        this.random = new Random();
    }

    public void seedUserWithCertificates() {
        executorService.execute(() -> {
            try {
                // Create user
                User user = new User();
                user.setFullName("Student 1");
                user.setEmail("student@e-uvt.ro");
                user.setPassword("1111111");
                user.setPhone("1234567890");
                user.setRole(User.ROLE_VOLUNTEER);
                user.setDateJoined(new Date());
                user.setLastLogin(new Date());
                user.setActive(true);

                // Insert user
                long userId = db.userDao().insert(user);
                
                if (userId > 0) {
                    // Create volunteer record
                    Volunteer volunteer = new Volunteer(userId);
                    volunteer.setBio("Student volunteer");
                    volunteer.setXpPoints(0);
                    volunteer.setTotalHours(0);
                    volunteer.setDateJoined(new Date());
                    
                    // Insert volunteer
                    long volunteerId = db.volunteerDao().insert(volunteer);
                    
                    if (volunteerId > 0) {
                        // Add 49 random certificates
                        for (int i = 0; i < 49; i++) {
                            Certificate certificate = createRandomCertificate((int)volunteerId);
                            db.certificateDao().insert(certificate);
                        }
                        Log.i(TAG, "Successfully created user with 49 certificates");
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error seeding user with certificates", e);
            }
        });
    }

    private Certificate createRandomCertificate(int volunteerId) {
        String[] titles = {
            "Community Service Certificate",
            "Volunteer Achievement Award",
            "Leadership Excellence Certificate",
            "Environmental Conservation Certificate",
            "Youth Mentorship Certificate",
            "Event Organization Certificate",
            "Fundraising Excellence Certificate",
            "Social Impact Certificate",
            "Team Collaboration Certificate",
            "Community Outreach Certificate"
        };

        String[] descriptions = {
            "Demonstrated exceptional commitment to community service",
            "Successfully completed volunteer program with outstanding performance",
            "Showed exemplary leadership skills in community projects",
            "Made significant contributions to environmental conservation efforts",
            "Successfully mentored youth in various programs",
            "Demonstrated excellent event organization skills",
            "Achieved outstanding results in fundraising campaigns",
            "Created meaningful social impact through volunteer work",
            "Exhibited excellent team collaboration skills",
            "Successfully conducted community outreach programs"
        };

        String[] skills = {
            "Leadership, Communication, Teamwork",
            "Project Management, Organization, Planning",
            "Problem Solving, Critical Thinking, Adaptability",
            "Interpersonal Skills, Empathy, Active Listening",
            "Time Management, Efficiency, Attention to Detail",
            "Public Speaking, Presentation, Facilitation",
            "Conflict Resolution, Mediation, Negotiation",
            "Creativity, Innovation, Resourcefulness",
            "Cultural Awareness, Diversity, Inclusion",
            "Technical Skills, Digital Literacy, Data Analysis"
        };

        String[] organizations = {
            "Community Service Center",
            "Youth Development Foundation",
            "Environmental Protection Agency",
            "Education Support Network",
            "Social Impact Initiative",
            "Volunteer Coordination Center",
            "Community Outreach Program",
            "Youth Mentorship Organization",
            "Environmental Conservation Group",
            "Social Services Foundation"
        };

        // Generate random date within the last year
        long oneYearAgo = System.currentTimeMillis() - (365L * 24 * 60 * 60 * 1000);
        long randomTime = oneYearAgo + (long)(random.nextDouble() * (System.currentTimeMillis() - oneYearAgo));
        Date issueDate = new Date(randomTime);

        // Create certificate
        Certificate certificate = new Certificate();
        certificate.setVolunteerId(volunteerId);
        certificate.setCertificateTitle(titles[random.nextInt(titles.length)]);
        certificate.setDescription(descriptions[random.nextInt(descriptions.length)]);
        certificate.setHoursCompleted(random.nextInt(20) + 1); // Random hours between 1 and 20
        certificate.setIssueDate(issueDate);
        certificate.setSkills(skills[random.nextInt(skills.length)]);
        certificate.setOrganizationName(organizations[random.nextInt(organizations.length)]);
        certificate.setVerified(true);
        certificate.setManual(false);
        certificate.setSupervisorAccepted(true);

        return certificate;
    }

    public void shutdown() {
        executorService.shutdown();
    }
} 