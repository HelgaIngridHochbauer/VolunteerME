package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.TypeConverters;

import com.example.projectpmd_volunteerme.data.db.DateConverter;

import java.util.Date;

@Entity(
    tableName = "activities",
    foreignKeys = {
        @ForeignKey(
            entity = Organization.class,
            parentColumns = "id",
            childColumns = "organization_id",
            onDelete = ForeignKey.CASCADE
        )
    }
)
@TypeConverters(DateConverter.class)
public class Activity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "organization_id")
    private int organizationId;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "date")
    private Date date;

    @ColumnInfo(name = "time")
    private String time;

    @ColumnInfo(name = "place")
    private String place;

    @ColumnInfo(name = "skills_needed")
    private String skillsNeeded;

    @ColumnInfo(name = "max_volunteers")
    private int maxVolunteers;

    @ColumnInfo(name = "current_volunteers")
    private int currentVolunteers;

    @ColumnInfo(name = "is_active")
    private boolean isActive;

    // Constructors
    public Activity() {
        this.isActive = true;
        this.currentVolunteers = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(int organizationId) {
        this.organizationId = organizationId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public String getSkillsNeeded() {
        return skillsNeeded;
    }

    public void setSkillsNeeded(String skillsNeeded) {
        this.skillsNeeded = skillsNeeded;
    }

    public int getMaxVolunteers() {
        return maxVolunteers;
    }

    public void setMaxVolunteers(int maxVolunteers) {
        this.maxVolunteers = maxVolunteers;
    }

    public int getCurrentVolunteers() {
        return currentVolunteers;
    }

    public void setCurrentVolunteers(int currentVolunteers) {
        this.currentVolunteers = currentVolunteers;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
} 