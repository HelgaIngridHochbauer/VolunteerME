package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.projectpmd_volunteerme.data.model.VolunteeringActivity;

import java.util.Date;
import java.util.List;

@Dao
public interface VolunteeringActivityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(VolunteeringActivity activity);

    @Update
    void update(VolunteeringActivity activity);

    @Delete
    void delete(VolunteeringActivity activity);

    @Query("SELECT * FROM volunteering_activities WHERE id = :id")
    LiveData<VolunteeringActivity> getActivityById(int id);

    @Query("SELECT * FROM volunteering_activities WHERE id = :id")
    VolunteeringActivity getActivityByIdSync(int id);

    @Query("SELECT * FROM volunteering_activities")
    LiveData<List<VolunteeringActivity>> getAllActivities();

    @Query("SELECT * FROM volunteering_activities")
    List<VolunteeringActivity> getAllActivitiesSync();

    @Query("SELECT * FROM volunteering_activities WHERE is_active = 1")
    LiveData<List<VolunteeringActivity>> getAllActiveActivities();

    @Query("SELECT * FROM volunteering_activities WHERE is_active = 1")
    List<VolunteeringActivity> getAllActiveActivitiesSync();

    @Query("SELECT * FROM volunteering_activities WHERE organization_id = :organizationId")
    LiveData<List<VolunteeringActivity>> getActivitiesByOrganization(int organizationId);

    @Query("SELECT * FROM volunteering_activities WHERE organization_id = :organizationId AND is_active = 1")
    LiveData<List<VolunteeringActivity>> getActiveActivitiesByOrganization(int organizationId);

    @Query("SELECT * FROM volunteering_activities WHERE organization_id = :organizationId AND is_active = 1")
    List<VolunteeringActivity> getActiveActivitiesByOrganizationSync(int organizationId);

    @Query("SELECT * FROM volunteering_activities WHERE end_date >= :currentDate AND is_active = 1")
    LiveData<List<VolunteeringActivity>> getUpcomingActivities(Date currentDate);

    @Query("SELECT * FROM volunteering_activities WHERE end_date >= :currentDate AND is_active = 1")
    List<VolunteeringActivity> getUpcomingActivitiesSync(Date currentDate);

    @Query("SELECT * FROM volunteering_activities WHERE is_active = 1 AND (name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%')")
    LiveData<List<VolunteeringActivity>> searchActivities(String query);

    @Query("SELECT * FROM volunteering_activities va " +
           "JOIN user_activities ua ON va.id = ua.activity_id " +
           "WHERE ua.user_id = :userId")
    LiveData<List<VolunteeringActivity>> getActivitiesByUser(int userId);

    @Query("SELECT * FROM volunteering_activities va " +
           "JOIN user_activities ua ON va.id = ua.activity_id " +
           "WHERE ua.user_id = :userId AND ua.status = :status")
    LiveData<List<VolunteeringActivity>> getActivitiesByUserAndStatus(int userId, String status);
} 