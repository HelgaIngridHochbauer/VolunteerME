package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.projectpmd_volunteerme.data.model.Activity;

import java.util.Date;
import java.util.List;

@Dao
public interface ActivityDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Activity activity);
    
    @Update
    void update(Activity activity);
    
    @Delete
    void delete(Activity activity);
    
    @Query("SELECT * FROM activities WHERE id = :id")
    LiveData<Activity> getActivityById(int id);
    
    @Query("SELECT * FROM activities WHERE organization_id = :organizationId")
    LiveData<List<Activity>> getActivitiesByOrganization(int organizationId);
    
    @Query("SELECT * FROM activities WHERE organization_id = :organizationId AND date >= :currentDate AND is_active = 1 ORDER BY date ASC LIMIT 4")
    LiveData<List<Activity>> getUpcomingActivities(int organizationId, Date currentDate);
    
    @Query("SELECT * FROM activities WHERE date >= :currentDate AND is_active = 1 ORDER BY date ASC")
    LiveData<List<Activity>> getAllUpcomingActivities(Date currentDate);
    
    @Query("SELECT * FROM activities WHERE organization_id = :organizationId AND is_active = 1")
    List<Activity> getActiveActivitiesByOrganizationSync(int organizationId);
} 