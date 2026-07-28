package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.projectpmd_volunteerme.data.model.PinnedActivity;
import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;

import java.util.List;

@Dao
public interface PinnedActivityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PinnedActivity pinnedActivity);

    @Delete
    void delete(PinnedActivity pinnedActivity);

    @Query("SELECT * FROM pinned_activities WHERE volunteer_id = :volunteerId")
    LiveData<List<PinnedActivity>> getPinnedActivitiesByVolunteer(int volunteerId);

    @Query("SELECT * FROM pinned_activities WHERE volunteer_id = :volunteerId")
    List<PinnedActivity> getPinnedActivitiesByVolunteerSync(int volunteerId);

    @Query("SELECT * FROM pinned_activities WHERE volunteer_id = :volunteerId AND activity_id = :activityId")
    PinnedActivity getPinnedActivitySync(int volunteerId, int activityId);

    @Transaction
    @Query("SELECT va.* FROM volunteering_activities va " +
           "JOIN pinned_activities pa ON va.id = pa.activity_id " +
           "WHERE pa.volunteer_id = :volunteerId " +
           "ORDER BY pa.pinned_at DESC")
    LiveData<List<VolunteeringActivity>> getPinnedVolunteeringActivities(int volunteerId);

    @Transaction
    @Query("SELECT va.* FROM volunteering_activities va " +
           "JOIN pinned_activities pa ON va.id = pa.activity_id " +
           "WHERE pa.volunteer_id = :volunteerId " +
           "ORDER BY pa.pinned_at DESC")
    List<VolunteeringActivity> getPinnedVolunteeringActivitiesSync(int volunteerId);
} 