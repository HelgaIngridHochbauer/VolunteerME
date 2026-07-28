package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;

import java.util.Date;

/**
 * Entity representing a volunteering activity
 */
@Entity(
    tableName = "volunteering_activities",
    foreignKeys = {
        @ForeignKey(
            entity = Organization.class,
            parentColumns = "id",
            childColumns = "organization_id",
            onDelete = ForeignKey.CASCADE
        )
    }
)
public class VolunteeringActivity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "location")
    private String location;

    @ColumnInfo(name = "start_date")
    private Date startDate;

    @ColumnInfo(name = "end_date")
    private Date endDate;

    @ColumnInfo(name = "hours")
    private int hours;

    @ColumnInfo(name = "max_volunteers")
    private int maxVolunteers;

    @ColumnInfo(name = "skills_gained")
    private String skillsGained;

    @ColumnInfo(name = "organization_id")
    private int organizationId;

    @ColumnInfo(name = "team_leader_name")
    private String teamLeaderName;

    @ColumnInfo(name = "team_leader_email")
    private String teamLeaderEmail;

    @ColumnInfo(name = "team_leader_phone")
    private String teamLeaderPhone;

    @ColumnInfo(name = "image_path")
    private String imagePath;

    @ColumnInfo(name = "is_active")
    private boolean isActive;

    // Constructors
    public VolunteeringActivity() {
        // Required empty constructor for Room
    }

    public VolunteeringActivity(String name, String description, String location, Date startDate, Date endDate, int hours, int organizationId) {
        this.name = name;
        this.description = description;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.hours = hours;
        this.organizationId = organizationId;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }

    public int getMaxVolunteers() {
        return maxVolunteers;
    }

    public void setMaxVolunteers(int maxVolunteers) {
        this.maxVolunteers = maxVolunteers;
    }

    public String getSkillsGained() {
        return skillsGained;
    }

    public void setSkillsGained(String skillsGained) {
        this.skillsGained = skillsGained;
    }

    public int getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(int organizationId) {
        this.organizationId = organizationId;
    }

    public String getTeamLeaderName() {
        return teamLeaderName;
    }

    public void setTeamLeaderName(String teamLeaderName) {
        this.teamLeaderName = teamLeaderName;
    }

    public String getTeamLeaderEmail() {
        return teamLeaderEmail;
    }

    public void setTeamLeaderEmail(String teamLeaderEmail) {
        this.teamLeaderEmail = teamLeaderEmail;
    }

    public String getTeamLeaderPhone() {
        return teamLeaderPhone;
    }

    public void setTeamLeaderPhone(String teamLeaderPhone) {
        this.teamLeaderPhone = teamLeaderPhone;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
} 