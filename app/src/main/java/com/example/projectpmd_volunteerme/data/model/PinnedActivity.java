package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(
    tableName = "pinned_activities",
    foreignKeys = {
        @ForeignKey(
            entity = Volunteer.class,
            parentColumns = "id",
            childColumns = "volunteer_id",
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
        @Index("volunteer_id"),
        @Index("activity_id")
    }
)
public class PinnedActivity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "volunteer_id")
    private int volunteerId;

    @ColumnInfo(name = "activity_id")
    private int activityId;

    @ColumnInfo(name = "pinned_at")
    private long pinnedAt;

    public PinnedActivity() {
        this.pinnedAt = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(int volunteerId) {
        this.volunteerId = volunteerId;
    }

    public int getActivityId() {
        return activityId;
    }

    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }

    public long getPinnedAt() {
        return pinnedAt;
    }

    public void setPinnedAt(long pinnedAt) {
        this.pinnedAt = pinnedAt;
    }
} 