package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.TypeConverters;
import androidx.room.Index;

import com.example.projectpmd_volunteerme.data.db.DateConverter;

import java.util.Date;

/**
 * Entity representing a volunteer in the application
 */
@Entity(
    tableName = "volunteers",
    foreignKeys = {
        @ForeignKey(
            entity = User.class,
            parentColumns = "id",
            childColumns = "user_id",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index(value = {"user_id"}, unique = true)
    }
)
@TypeConverters(DateConverter.class)
public class Volunteer {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "user_id")
    private long userId;
    
    @ColumnInfo(name = "bio")
    private String bio;
    
    @ColumnInfo(name = "profile_pic")
    private String profilePicPath;
    
    @ColumnInfo(name = "xp_points")
    private int xpPoints;
    
    @ColumnInfo(name = "bamboo_level")
    private int bambooLevel;
    
    @ColumnInfo(name = "total_hours")
    private int totalHours;
    
    @ColumnInfo(name = "skills")
    private String skills;
    
    @ColumnInfo(name = "date_joined")
    private Date dateJoined;
    
    @ColumnInfo(name = "interests")
    private String interests;
    
    @ColumnInfo(name = "availability")
    private String availability;
    
    @ColumnInfo(name = "education")
    private String education;
    
    @ColumnInfo(name = "location")
    private String location;
    
    // Constructors
    public Volunteer() {
        // Required empty constructor for Room
        this.xpPoints = 0;
        this.bambooLevel = 1;
        this.totalHours = 0;
        this.dateJoined = new Date();
    }
    
    public Volunteer(long userId) {
        this.userId = userId;
        this.xpPoints = 0;
        this.bambooLevel = 1;
        this.totalHours = 0;
        this.dateJoined = new Date();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public String getBio() {
        return bio;
    }
    
    public void setBio(String bio) {
        this.bio = bio;
    }
    
    public String getProfilePicPath() {
        return profilePicPath;
    }
    
    public void setProfilePicPath(String profilePicPath) {
        this.profilePicPath = profilePicPath;
    }
    
    public int getXpPoints() {
        return xpPoints;
    }
    
    public void setXpPoints(int xpPoints) {
        this.xpPoints = xpPoints;
        // Update bamboo level based on XP points
        this.bambooLevel = calculateBambooLevel(xpPoints);
    }
    
    public int getBambooLevel() {
        return bambooLevel;
    }
    
    public void setBambooLevel(int bambooLevel) {
        this.bambooLevel = bambooLevel;
    }
    
    public int getTotalHours() {
        return totalHours;
    }
    
    public void setTotalHours(int totalHours) {
        this.totalHours = totalHours;
    }
    
    public String getSkills() {
        return skills;
    }
    
    public void setSkills(String skills) {
        this.skills = skills;
    }
    
    public Date getDateJoined() {
        return dateJoined;
    }
    
    public void setDateJoined(Date dateJoined) {
        this.dateJoined = dateJoined;
    }
    
    public String getInterests() {
        return interests;
    }
    
    public void setInterests(String interests) {
        this.interests = interests;
    }
    
    public String getAvailability() {
        return availability;
    }
    
    public void setAvailability(String availability) {
        this.availability = availability;
    }
    
    public String getEducation() {
        return education;
    }
    
    public void setEducation(String education) {
        this.education = education;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    /**
     * Calculate bamboo level based on XP points
     * Level 1: 0-100 XP
     * Level 2: 101-250 XP
     * Level 3: 251-500 XP
     * Level 4: 501-1000 XP
     * Level 5: 1001+ XP
     */
    private int calculateBambooLevel(int xp) {
        if (xp <= 100) return 1;
        else if (xp <= 250) return 2;
        else if (xp <= 500) return 3;
        else if (xp <= 1000) return 4;
        else return 5;
    }
    
    /**
     * Add XP points and update bamboo level
     */
    public void addXpPoints(int points) {
        this.xpPoints += points;
        this.bambooLevel = calculateBambooLevel(this.xpPoints);
    }
    
    /**
     * Add volunteer hours to total
     */
    public void addHours(int hours) {
        this.totalHours += hours;
    }
    
    /**
     * Get volunteer hours (alias for getTotalHours for better code readability)
     */
    public int getVolunteerHours() {
        return totalHours;
    }
    
    /**
     * Get completed activities count
     * This is a derived value that can be calculated based on certificates or user activities
     * For simplicity, we'll estimate it based on XP points
     */
    public int getCompletedActivities() {
        // A simple estimation - 1 activity per 50 XP
        return Math.max(1, xpPoints / 50);
    }
} 