package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Entity representing the relationship between a user and a volunteering activity
 */
@Entity(
    tableName = "user_activities",
    foreignKeys = {
        @ForeignKey(
            entity = User.class,
            parentColumns = "id",
            childColumns = "user_id",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = VolunteeringActivity.class,
            parentColumns = "id",
            childColumns = "activity_id",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index(value = {"user_id", "activity_id"}, unique = true)
    }
)
public class UserActivity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "user_id")
    private int userId;

    @ColumnInfo(name = "activity_id")
    private int activityId;

    @ColumnInfo(name = "status")
    private String status; // "APPLIED", "ACCEPTED", "COMPLETED", "CERTIFIED"

    @ColumnInfo(name = "completed_hours")
    private int completedHours;

    @ColumnInfo(name = "certificate_id")
    private Integer certificateId; // Can be null if not certified yet

    // Constructors
    public UserActivity() {
        // Required empty constructor for Room
    }

    public UserActivity(int userId, int activityId) {
        this.userId = userId;
        this.activityId = activityId;
        this.status = "APPLIED";
        this.completedHours = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getActivityId() {
        return activityId;
    }

    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getCompletedHours() {
        return completedHours;
    }

    public void setCompletedHours(int completedHours) {
        this.completedHours = completedHours;
    }

    public Integer getCertificateId() {
        return certificateId;
    }

    public void setCertificateId(Integer certificateId) {
        this.certificateId = certificateId;
    }

    /**
     * Mark the activity as completed
     */
    public void markCompleted(int hours) {
        this.status = "COMPLETED";
        this.completedHours = hours;
    }

    /**
     * Mark the activity as certified and link to certificate
     */
    public void markCertified(int certificateId) {
        this.status = "CERTIFIED";
        this.certificateId = certificateId;
    }
} 