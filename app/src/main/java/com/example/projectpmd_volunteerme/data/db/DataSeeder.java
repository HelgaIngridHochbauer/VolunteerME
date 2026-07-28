package com.example.projectpmd_volunteerme.data.db;

import android.content.Context;
import android.util.Log;

import com.example.projectpmd_volunteerme.data.model.Certificate;
import com.example.projectpmd_volunteerme.data.model.Organization;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.UserActivity;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;
import com.example.projectpmd_volunteerme.data.model.Volunteer;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Class to seed the database with mock data
 */
public class DataSeeder {
    
    private static final String TAG = "DataSeeder";
    private final AppDatabase db;
    private final ExecutorService executorService;
    private final SimpleDateFormat dateFormat;
    
    public DataSeeder(Context context) {
        db = AppDatabase.getInstance(context);
        executorService = Executors.newSingleThreadExecutor();
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    }
    
    /**
     * Seeds the database with mock data
     */
    public void seedDatabase() {
        executorService.execute(() -> {
            try {
                // Check if data already exists
                if (db.userDao().getCount() > 0) {
                    Log.d(TAG, "Database already has data. Skipping seed.");
                    return;
                }
                
                Log.d(TAG, "Seeding database with initial data...");
                
                // Seed users
                seedUsers();
                
                // Seed organizations
                seedOrganizations();
                
                // Seed volunteering activities
                seedActivities();
                
                // Seed user activities (applications/enrollments)
                seedUserActivities();
                
                // Seed certificates
                seedCertificates();
                
                Log.d(TAG, "Database seeding completed successfully!");
                
            } catch (Exception e) {
                Log.e(TAG, "Error seeding database: " + e.getMessage(), e);
                e.printStackTrace();
            }
        });
    }
    
    private void seedUsers() throws ParseException {
        // First create the test users expected by the LoginActivity
        // Test volunteer user
        User testVolunteer = new User();
        testVolunteer.setId(1);
        testVolunteer.setFullName("Test Volunteer");
        testVolunteer.setEmail("volunteer@test.com");
        testVolunteer.setPassword("password");
        testVolunteer.setPhone("123-456-7890");
        testVolunteer.setDateJoined(new Date());
        testVolunteer.setRole(User.ROLE_VOLUNTEER);
        
        // Test organization user
        User testOrg = new User();
        testOrg.setId(2);
        testOrg.setFullName("Test Organization");
        testOrg.setEmail("org@test.com");
        testOrg.setPassword("password");
        testOrg.setPhone("987-654-3210");
        testOrg.setDateJoined(new Date());
        testOrg.setRole(User.ROLE_ORGANIZATION);
        
        // Insert test users
        long testUserId1 = db.userDao().insert(testVolunteer);
        long testUserId2 = db.userDao().insert(testOrg);
        
        // Create volunteer record for test volunteer
        Volunteer testVolunteerRecord = new Volunteer((int)testUserId1);
        testVolunteerRecord.setBio("I am a test volunteer account.");
        testVolunteerRecord.setXpPoints(250);
        testVolunteerRecord.setTotalHours(45);
        testVolunteerRecord.setDateJoined(new Date());
        db.volunteerDao().insert(testVolunteerRecord);
        
        // Create organization record for test organization
        Organization testOrgRecord = new Organization((int)testUserId2, "Test Organization", "123 Test St");
        testOrgRecord.setDescription("This is a test organization account.");
        testOrgRecord.setVerified(true);
        testOrgRecord.setDateJoined(new Date());
        db.organizationDao().insert(testOrgRecord);
        
        // Create mock users
        User user1 = new User();
        user1.setFullName("John Doe");
        user1.setEmail("john.doe@example.com");
        user1.setPassword("password123"); // In a real app, this would be hashed
        user1.setPhone("555-123-4567");
        user1.setDateJoined(dateFormat.parse("2023-01-15"));
        user1.setRole(User.ROLE_VOLUNTEER);
        
        User user2 = new User();
        user2.setFullName("Jane Smith");
        user2.setEmail("jane.smith@example.com");
        user2.setPassword("password123");
        user2.setPhone("555-987-6543");
        user2.setDateJoined(dateFormat.parse("2023-02-28"));
        user2.setRole(User.ROLE_VOLUNTEER);
        
        User user3 = new User();
        user3.setFullName("Michael Johnson");
        user3.setEmail("michael.j@example.com");
        user3.setPassword("password123");
        user3.setPhone("555-456-7890");
        user3.setDateJoined(dateFormat.parse("2023-03-10"));
        user3.setRole(User.ROLE_VOLUNTEER);
        
        User user4 = new User();
        user4.setFullName("Emily Wilson");
        user4.setEmail("emily.w@example.com");
        user4.setPassword("password123");
        user4.setPhone("555-789-0123");
        user4.setDateJoined(dateFormat.parse("2023-01-05"));
        user4.setRole(User.ROLE_VOLUNTEER);
        
        User user5 = new User();
        user5.setFullName("David Chen");
        user5.setEmail("david.c@example.com");
        user5.setPassword("password123");
        user5.setPhone("555-234-5678");
        user5.setDateJoined(dateFormat.parse("2023-04-20"));
        user5.setRole(User.ROLE_VOLUNTEER);
        
        // Create organizations as users first
        User orgUser1 = new User();
        orgUser1.setFullName("Green Earth Initiative");
        orgUser1.setEmail("contact@greenearth.org");
        orgUser1.setPassword("password123");
        orgUser1.setPhone("555-111-2222");
        orgUser1.setDateJoined(dateFormat.parse("2022-05-10"));
        orgUser1.setRole(User.ROLE_ORGANIZATION);
        
        User orgUser2 = new User();
        orgUser2.setFullName("Community Builders Association");
        orgUser2.setEmail("info@communitybuilders.org");
        orgUser2.setPassword("password123");
        orgUser2.setPhone("555-333-4444");
        orgUser2.setDateJoined(dateFormat.parse("2022-03-15"));
        orgUser2.setRole(User.ROLE_ORGANIZATION);
        
        User orgUser3 = new User();
        orgUser3.setFullName("Tech For Good");
        orgUser3.setEmail("contact@techforgood.org");
        orgUser3.setPassword("password123");
        orgUser3.setPhone("555-555-6666");
        orgUser3.setDateJoined(dateFormat.parse("2022-07-22"));
        orgUser3.setRole(User.ROLE_ORGANIZATION);
        
        User orgUser4 = new User();
        orgUser4.setFullName("Animal Rescue Network");
        orgUser4.setEmail("help@animalrescue.org");
        orgUser4.setPassword("password123");
        orgUser4.setPhone("555-777-8888");
        orgUser4.setDateJoined(dateFormat.parse("2022-04-05"));
        orgUser4.setRole(User.ROLE_ORGANIZATION);
        
        User orgUser5 = new User();
        orgUser5.setFullName("Education For All");
        orgUser5.setEmail("info@educationforall.org");
        orgUser5.setPassword("password123");
        orgUser5.setPhone("555-999-0000");
        orgUser5.setDateJoined(dateFormat.parse("2022-06-12"));
        orgUser5.setRole(User.ROLE_ORGANIZATION);
        
        // Insert users into database
        long userId1 = db.userDao().insert(user1);
        long userId2 = db.userDao().insert(user2);
        long userId3 = db.userDao().insert(user3);
        long userId4 = db.userDao().insert(user4);
        long userId5 = db.userDao().insert(user5);
        
        long orgUserId1 = db.userDao().insert(orgUser1);
        long orgUserId2 = db.userDao().insert(orgUser2);
        long orgUserId3 = db.userDao().insert(orgUser3);
        long orgUserId4 = db.userDao().insert(orgUser4);
        long orgUserId5 = db.userDao().insert(orgUser5);
        
        // Create volunteer records for users
        Volunteer volunteer1 = new Volunteer((int)userId1);
        volunteer1.setBio("I am passionate about environmental conservation and community service.");
        volunteer1.setXpPoints(250);
        volunteer1.setProfilePicPath("user1.jpg");
        volunteer1.setDateJoined(dateFormat.parse("2023-01-15"));
        
        Volunteer volunteer2 = new Volunteer((int)userId2);
        volunteer2.setBio("Education advocate and volunteer coordinator with 5 years experience.");
        volunteer2.setXpPoints(520);
        volunteer2.setProfilePicPath("user2.jpg");
        volunteer2.setDateJoined(dateFormat.parse("2023-02-28"));
        
        Volunteer volunteer3 = new Volunteer((int)userId3);
        volunteer3.setBio("Software developer interested in using technology for social good.");
        volunteer3.setXpPoints(150);
        volunteer3.setProfilePicPath("user3.jpg");
        volunteer3.setDateJoined(dateFormat.parse("2023-03-10"));
        
        Volunteer volunteer4 = new Volunteer((int)userId4);
        volunteer4.setBio("Healthcare professional with a passion for community wellbeing.");
        volunteer4.setXpPoints(350);
        volunteer4.setProfilePicPath("user4.jpg");
        volunteer4.setDateJoined(dateFormat.parse("2023-01-05"));
        
        Volunteer volunteer5 = new Volunteer((int)userId5);
        volunteer5.setBio("Student volunteer interested in environmental and animal welfare causes.");
        volunteer5.setXpPoints(80);
        volunteer5.setProfilePicPath("user5.jpg");
        volunteer5.setDateJoined(dateFormat.parse("2023-04-20"));
        
        // Insert volunteers into database
        db.volunteerDao().insert(volunteer1);
        db.volunteerDao().insert(volunteer2);
        db.volunteerDao().insert(volunteer3);
        db.volunteerDao().insert(volunteer4);
        db.volunteerDao().insert(volunteer5);
    }
    
    private void seedOrganizations() throws ParseException {
        // Create mock organizations - using the user IDs from the user table
        // Get organization users
        User orgUser1 = db.userDao().getUserByEmailSync("contact@greenearth.org");
        User orgUser2 = db.userDao().getUserByEmailSync("info@communitybuilders.org");
        User orgUser3 = db.userDao().getUserByEmailSync("contact@techforgood.org");
        User orgUser4 = db.userDao().getUserByEmailSync("help@animalrescue.org");
        User orgUser5 = db.userDao().getUserByEmailSync("info@educationforall.org");
        
        // Organization 1
        Organization org1 = new Organization();
        org1.setUserId(orgUser1.getId());
        org1.setName("Green Earth Initiative");
        org1.setDescription("Dedicated to environmental conservation through community action.");
        org1.setWebsite("www.greenearth.org");
        org1.setAddress("123 Pine St, Portland, OR 97201");
        org1.setImagePath("green_earth.jpg");
        org1.setVerified(true);
        org1.setDateJoined(orgUser1.getDateJoined());
        
        // Organization 2
        Organization org2 = new Organization();
        org2.setUserId(orgUser2.getId());
        org2.setName("Community Builders Association");
        org2.setDescription("Working to strengthen communities through volunteer initiatives.");
        org2.setWebsite("www.communitybuilders.org");
        org2.setAddress("456 Oak Ave, Seattle, WA 98101");
        org2.setImagePath("community_builders.jpg");
        org2.setVerified(true);
        org2.setDateJoined(orgUser2.getDateJoined());
        
        // Organization 3
        Organization org3 = new Organization();
        org3.setUserId(orgUser3.getId());
        org3.setName("Tech For Good");
        org3.setDescription("Leveraging technology to solve social and environmental challenges.");
        org3.setWebsite("www.techforgood.org");
        org3.setAddress("789 Maple Rd, San Francisco, CA 94103");
        org3.setImagePath("tech_for_good.jpg");
        org3.setVerified(true);
        org3.setDateJoined(orgUser3.getDateJoined());
        
        // Organization 4
        Organization org4 = new Organization();
        org4.setUserId(orgUser4.getId());
        org4.setName("Animal Rescue Network");
        org4.setDescription("Saving and rehoming abandoned and injured animals.");
        org4.setWebsite("www.animalrescue.org");
        org4.setAddress("321 Elm Blvd, Denver, CO 80202");
        org4.setImagePath("animal_rescue.jpg");
        org4.setVerified(true);
        org4.setDateJoined(orgUser4.getDateJoined());
        
        // Organization 5
        Organization org5 = new Organization();
        org5.setUserId(orgUser5.getId());
        org5.setName("Education For All");
        org5.setDescription("Providing educational opportunities for underserved communities.");
        org5.setWebsite("www.educationforall.org");
        org5.setAddress("654 Birch Ln, Chicago, IL 60601");
        org5.setImagePath("education_for_all.jpg");
        org5.setVerified(true);
        org5.setDateJoined(orgUser5.getDateJoined());
        
        // Insert organizations into database
        db.organizationDao().insert(org1);
        db.organizationDao().insert(org2);
        db.organizationDao().insert(org3);
        db.organizationDao().insert(org4);
        db.organizationDao().insert(org5);
    }
    
    private void seedActivities() throws ParseException {
        // Create mock volunteering activities
        
        // Green Earth Initiative Activities
        VolunteeringActivity activity1 = new VolunteeringActivity();
        activity1.setName("Beach Cleanup Day");
        activity1.setDescription("Join us for a day of cleaning up Marine Beach. Gloves and bags will be provided.");
        activity1.setLocation("Marine Beach, Seattle, WA");
        activity1.setStartDate(dateFormat.parse("2023-06-15"));
        activity1.setEndDate(dateFormat.parse("2023-06-15"));
        activity1.setHours(4);
        activity1.setMaxVolunteers(50);
        activity1.setSkillsGained("Environmental awareness, teamwork, community engagement");
        activity1.setOrganizationId(1); // Green Earth Initiative
        activity1.setTeamLeaderName("Mark Wilson");
        activity1.setTeamLeaderEmail("mark@greenearth.org");
        activity1.setTeamLeaderPhone("555-123-9876");
        activity1.setImagePath("beach_cleanup.jpg");
        activity1.setActive(true);
        
        VolunteeringActivity activity2 = new VolunteeringActivity();
        activity2.setName("Urban Garden Planting");
        activity2.setDescription("Help create an urban garden in the downtown area. No experience needed!");
        activity2.setLocation("Central Park, Portland, OR");
        activity2.setStartDate(dateFormat.parse("2023-07-10"));
        activity2.setEndDate(dateFormat.parse("2023-07-10"));
        activity2.setHours(6);
        activity2.setMaxVolunteers(30);
        activity2.setSkillsGained("Gardening, sustainability, urban planning");
        activity2.setOrganizationId(1); // Green Earth Initiative
        activity2.setTeamLeaderName("Sarah Johnson");
        activity2.setTeamLeaderEmail("sarah@greenearth.org");
        activity2.setTeamLeaderPhone("555-234-8765");
        activity2.setImagePath("urban_garden.jpg");
        activity2.setActive(true);
        
        // Community Builders Association Activities
        VolunteeringActivity activity3 = new VolunteeringActivity();
        activity3.setName("Neighborhood Revitalization");
        activity3.setDescription("Painting, cleaning, and beautifying the Oak Street neighborhood.");
        activity3.setLocation("Oak Street Community Center, Seattle, WA");
        activity3.setStartDate(dateFormat.parse("2023-06-22"));
        activity3.setEndDate(dateFormat.parse("2023-06-23"));
        activity3.setHours(10);
        activity3.setMaxVolunteers(40);
        activity3.setSkillsGained("Painting, construction, community development");
        activity3.setOrganizationId(2); // Community Builders Association
        activity3.setTeamLeaderName("Robert Brown");
        activity3.setTeamLeaderEmail("robert@communitybuilders.org");
        activity3.setTeamLeaderPhone("555-345-7654");
        activity3.setImagePath("neighborhood.jpg");
        activity3.setActive(true);
        
        VolunteeringActivity activity4 = new VolunteeringActivity();
        activity4.setName("Food Bank Assistance");
        activity4.setDescription("Sort and pack food donations at the main distribution center.");
        activity4.setLocation("City Food Bank, Seattle, WA");
        activity4.setStartDate(dateFormat.parse("2023-07-05"));
        activity4.setEndDate(dateFormat.parse("2023-07-05"));
        activity4.setHours(3);
        activity4.setMaxVolunteers(25);
        activity4.setSkillsGained("Food safety, logistics, social service");
        activity4.setOrganizationId(2); // Community Builders Association
        activity4.setTeamLeaderName("Amy Parker");
        activity4.setTeamLeaderEmail("amy@communitybuilders.org");
        activity4.setTeamLeaderPhone("555-456-6543");
        activity4.setImagePath("food_bank.jpg");
        activity4.setActive(true);
        
        // Tech For Good Activities
        VolunteeringActivity activity5 = new VolunteeringActivity();
        activity5.setName("Coding Workshop for Kids");
        activity5.setDescription("Teach basic coding concepts to middle school students. Beginner-friendly curriculum provided.");
        activity5.setLocation("Tech Center, San Francisco, CA");
        activity5.setStartDate(dateFormat.parse("2023-06-30"));
        activity5.setEndDate(dateFormat.parse("2023-06-30"));
        activity5.setHours(5);
        activity5.setMaxVolunteers(15);
        activity5.setSkillsGained("Teaching, coding, mentorship");
        activity5.setOrganizationId(3); // Tech For Good
        activity5.setTeamLeaderName("Daniel Lee");
        activity5.setTeamLeaderEmail("daniel@techforgood.org");
        activity5.setTeamLeaderPhone("555-567-5432");
        activity5.setImagePath("coding_workshop.jpg");
        activity5.setActive(true);
        
        // Animal Rescue Network Activities
        VolunteeringActivity activity6 = new VolunteeringActivity();
        activity6.setName("Shelter Helper");
        activity6.setDescription("Assist with animal care, cleaning, and socialization at our main shelter location.");
        activity6.setLocation("Animal Rescue Center, Denver, CO");
        activity6.setStartDate(dateFormat.parse("2023-07-15"));
        activity6.setEndDate(dateFormat.parse("2023-08-15"));
        activity6.setHours(40);
        activity6.setMaxVolunteers(20);
        activity6.setSkillsGained("Animal care, shelter operations, compassion");
        activity6.setOrganizationId(4); // Animal Rescue Network
        activity6.setTeamLeaderName("Jessica Martinez");
        activity6.setTeamLeaderEmail("jessica@animalrescue.org");
        activity6.setTeamLeaderPhone("555-678-4321");
        activity6.setImagePath("animal_shelter.jpg");
        activity6.setActive(true);
        
        // Education For All Activities
        VolunteeringActivity activity7 = new VolunteeringActivity();
        activity7.setName("Afterschool Tutoring");
        activity7.setDescription("Provide academic support to elementary students in math and reading.");
        activity7.setLocation("Westside Elementary School, Chicago, IL");
        activity7.setStartDate(dateFormat.parse("2023-09-05"));
        activity7.setEndDate(dateFormat.parse("2023-12-15"));
        activity7.setHours(30);
        activity7.setMaxVolunteers(25);
        activity7.setSkillsGained("Tutoring, patience, communication");
        activity7.setOrganizationId(5); // Education For All
        activity7.setTeamLeaderName("Michael Thompson");
        activity7.setTeamLeaderEmail("michael@educationforall.org");
        activity7.setTeamLeaderPhone("555-789-3210");
        activity7.setImagePath("tutoring.jpg");
        activity7.setActive(true);
        
        VolunteeringActivity activity8 = new VolunteeringActivity();
        activity8.setName("Library Reading Program");
        activity8.setDescription("Read with children ages 5-10 and help foster a love of reading.");
        activity8.setLocation("Main Public Library, Chicago, IL");
        activity8.setStartDate(dateFormat.parse("2023-07-08"));
        activity8.setEndDate(dateFormat.parse("2023-07-08"));
        activity8.setHours(2);
        activity8.setMaxVolunteers(10);
        activity8.setSkillsGained("Reading instruction, youth engagement, public speaking");
        activity8.setOrganizationId(5); // Education For All
        activity8.setTeamLeaderName("Lisa Wong");
        activity8.setTeamLeaderEmail("lisa@educationforall.org");
        activity8.setTeamLeaderPhone("555-890-2109");
        activity8.setImagePath("library_reading.jpg");
        activity8.setActive(true);
        
        // Insert activities into database
        db.volunteeringActivityDao().insert(activity1);
        db.volunteeringActivityDao().insert(activity2);
        db.volunteeringActivityDao().insert(activity3);
        db.volunteeringActivityDao().insert(activity4);
        db.volunteeringActivityDao().insert(activity5);
        db.volunteeringActivityDao().insert(activity6);
        db.volunteeringActivityDao().insert(activity7);
        db.volunteeringActivityDao().insert(activity8);
    }
    
    private void seedUserActivities() {
        // User 1 (John Doe) activities
        UserActivity ua1 = new UserActivity(1, 1); // Beach Cleanup
        ua1.setStatus("COMPLETED");
        ua1.setCompletedHours(4);
        
        UserActivity ua2 = new UserActivity(1, 3); // Neighborhood Revitalization
        ua2.setStatus("ENROLLED");
        
        UserActivity ua3 = new UserActivity(1, 5); // Coding Workshop
        ua3.setStatus("APPLIED");
        
        // User 2 (Jane Smith) activities
        UserActivity ua4 = new UserActivity(2, 2); // Urban Garden
        ua4.setStatus("ENROLLED");
        
        UserActivity ua5 = new UserActivity(2, 4); // Food Bank
        ua5.setStatus("COMPLETED");
        ua5.setCompletedHours(3);
        
        UserActivity ua6 = new UserActivity(2, 7); // Afterschool Tutoring
        ua6.setStatus("ENROLLED");
        
        // User 3 (Michael Johnson) activities
        UserActivity ua7 = new UserActivity(3, 5); // Coding Workshop
        ua7.setStatus("ENROLLED");
        
        // User 4 (Emily Wilson) activities
        UserActivity ua8 = new UserActivity(4, 1); // Beach Cleanup
        ua8.setStatus("COMPLETED");
        ua8.setCompletedHours(4);
        
        UserActivity ua9 = new UserActivity(4, 6); // Shelter Helper
        ua9.setStatus("ENROLLED");
        
        UserActivity ua10 = new UserActivity(4, 8); // Library Reading
        ua10.setStatus("APPLIED");
        
        // User 5 (David Chen) activities
        UserActivity ua11 = new UserActivity(5, 2); // Urban Garden
        ua11.setStatus("APPLIED");
        
        // Insert user activities into database
        db.userActivityDao().insert(ua1);
        db.userActivityDao().insert(ua2);
        db.userActivityDao().insert(ua3);
        db.userActivityDao().insert(ua4);
        db.userActivityDao().insert(ua5);
        db.userActivityDao().insert(ua6);
        db.userActivityDao().insert(ua7);
        db.userActivityDao().insert(ua8);
        db.userActivityDao().insert(ua9);
        db.userActivityDao().insert(ua10);
        db.userActivityDao().insert(ua11);
    }
    
    private void seedCertificates() throws ParseException {
        // Get volunteer records
        User user1 = db.userDao().getUserByEmailSync("john.doe@example.com");
        User user2 = db.userDao().getUserByEmailSync("jane.smith@example.com");
        User user4 = db.userDao().getUserByEmailSync("emily.w@example.com");
        
        Volunteer volunteer1 = db.volunteerDao().getVolunteerByUserIdSync(user1.getId());
        Volunteer volunteer2 = db.volunteerDao().getVolunteerByUserIdSync(user2.getId());
        Volunteer volunteer4 = db.volunteerDao().getVolunteerByUserIdSync(user4.getId());
        
        // Get organizations
        User orgUser1 = db.userDao().getUserByEmailSync("contact@greenearth.org");
        User orgUser2 = db.userDao().getUserByEmailSync("info@communitybuilders.org");
        User orgUser3 = db.userDao().getUserByEmailSync("contact@techforgood.org");
        User orgUser5 = db.userDao().getUserByEmailSync("info@educationforall.org");
        
        Organization org1 = db.organizationDao().getOrganizationByUserIdSync(orgUser1.getId());
        Organization org2 = db.organizationDao().getOrganizationByUserIdSync(orgUser2.getId());
        Organization org3 = db.organizationDao().getOrganizationByUserIdSync(orgUser3.getId());
        Organization org5 = db.organizationDao().getOrganizationByUserIdSync(orgUser5.getId());
        
        // Create Certificate 1 - Automatic certificate for a completed activity
        Certificate cert1 = new Certificate();
        cert1.setVolunteerId(volunteer1.getId());
        cert1.setActivityId(1); // Beach Cleanup activity ID
        cert1.setOrganizationId(org1.getId()); // Green Earth Initiative
        cert1.setCertificateTitle("Beach Cleanup Participation Certificate");
        cert1.setDescription("Successfully completed 5 hours of beach cleanup and waste sorting.");
        cert1.setHoursCompleted(5);
        cert1.setIssueDate(dateFormat.parse("2023-06-15"));
        cert1.setSkills("Environmental conservation, teamwork, waste management");
        cert1.setOrganizationName("Green Earth Initiative");
        cert1.setOrganizationSignaturePath("signature_org1.jpg");
        cert1.setVolunteerSignaturePath("signature_user1.jpg");
        cert1.setCertificatePath("certificate1.pdf");
        cert1.setVerified(true);
        cert1.setManual(false);
        cert1.setSupervisorName("Mark Wilson");
        cert1.setSupervisorContact("mark@greenearth.org");
        cert1.setSupervisorAccepted(true);
        
        // Create Certificate 2 - Automatic certificate for a completed activity
        Certificate cert2 = new Certificate();
        cert2.setVolunteerId(volunteer2.getId());
        cert2.setActivityId(3); // Coding Workshop activity ID
        cert2.setOrganizationId(org3.getId()); // Tech For Good
        cert2.setCertificateTitle("Coding Workshop Instructor Certificate");
        cert2.setDescription("Successfully led a coding workshop for 15 underserved youth.");
        cert2.setHoursCompleted(8);
        cert2.setIssueDate(dateFormat.parse("2023-07-10"));
        cert2.setSkills("Teaching, coding, communication, mentorship");
        cert2.setOrganizationName("Tech For Good");
        cert2.setOrganizationSignaturePath("signature_org3.jpg");
        cert2.setVolunteerSignaturePath("signature_user2.jpg");
        cert2.setCertificatePath("certificate2.pdf");
        cert2.setVerified(true);
        cert2.setManual(false);
        cert2.setSupervisorName("Daniel Lee");
        cert2.setSupervisorContact("daniel@techforgood.org");
        cert2.setSupervisorAccepted(true);
        
        // Create Certificate 3 - Manual certificate
        Certificate cert3 = new Certificate();
        cert3.setVolunteerId(volunteer4.getId());
        cert3.setActivityId(null); // Manual certificate, no activity
        cert3.setOrganizationId(null); // Manual certificate, no linked org
        cert3.setCertificateTitle("First Aid Training Certificate");
        cert3.setDescription("Completed a comprehensive first aid and CPR training course.");
        cert3.setHoursCompleted(12);
        cert3.setIssueDate(dateFormat.parse("2023-05-20"));
        cert3.setSkills("First aid, CPR, emergency response");
        cert3.setOrganizationName("Red Cross");
        cert3.setVolunteerSignaturePath("signature_user4.jpg");
        cert3.setCertificatePath("certificate3.pdf");
        cert3.setVerified(false); // Pending verification
        cert3.setManual(true);
        cert3.setSupervisorName("Dr. James Roberts");
        cert3.setSupervisorContact("jroberts@redcross.org");
        cert3.setSupervisorAccepted(true);
        
        // Create Certificate 4 - Manual certificate
        Certificate cert4 = new Certificate();
        cert4.setVolunteerId(volunteer1.getId());
        cert4.setActivityId(null); // Manual certificate, no activity
        cert4.setOrganizationId(org5.getId()); // Education For All - Already existed and verified
        cert4.setCertificateTitle("Tutoring Excellence Award");
        cert4.setDescription("Provided 20 hours of math and science tutoring to high school students.");
        cert4.setHoursCompleted(20);
        cert4.setIssueDate(dateFormat.parse("2023-04-15"));
        cert4.setSkills("Tutoring, teaching, mathematics, science");
        cert4.setOrganizationName("Education For All");
        cert4.setOrganizationSignaturePath("signature_org5.jpg");
        cert4.setVolunteerSignaturePath("signature_user1.jpg");
        cert4.setCertificatePath("certificate4.pdf");
        cert4.setVerified(true); // Already verified
        cert4.setManual(true);
        cert4.setSupervisorName("Michael Thompson");
        cert4.setSupervisorContact("michael@educationforall.org");
        cert4.setSupervisorAccepted(true);
        
        // Insert certificates into database
        db.certificateDao().insert(cert1);
        db.certificateDao().insert(cert2);
        db.certificateDao().insert(cert3);
        db.certificateDao().insert(cert4);
    }
    
    /**
     * Cleans up resources
     */
    public void shutdown() {
        executorService.shutdown();
    }
} 