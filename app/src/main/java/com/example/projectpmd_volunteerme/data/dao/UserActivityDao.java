package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.projectpmd_volunteerme.data.model.UserActivity;

import java.util.List;

@Dao
public interface UserActivityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UserActivity userActivity);

    @Update
    void update(UserActivity userActivity);

    @Delete
    void delete(UserActivity userActivity);

    @Query("SELECT * FROM user_activities WHERE id = :id")
    LiveData<UserActivity> getUserActivityById(int id);

    @Query("SELECT * FROM user_activities WHERE user_id = :userId AND activity_id = :activityId LIMIT 1")
    UserActivity getUserActivityByUserAndActivity(int userId, int activityId);

    @Query("SELECT * FROM user_activities WHERE user_id = :userId")
    LiveData<List<UserActivity>> getUserActivitiesByUser(int userId);

    @Query("SELECT * FROM user_activities WHERE activity_id = :activityId")
    LiveData<List<UserActivity>> getUserActivitiesByActivity(int activityId);

    @Query("SELECT * FROM user_activities WHERE user_id = :userId AND status = :status")
    LiveData<List<UserActivity>> getUserActivitiesByStatus(int userId, String status);

    @Query("UPDATE user_activities SET status = :status WHERE id = :userActivityId")
    void updateStatus(int userActivityId, String status);

    @Query("UPDATE user_activities SET status = 'COMPLETED', completed_hours = :hours WHERE id = :userActivityId")
    void markAsCompleted(int userActivityId, int hours);

    @Query("UPDATE user_activities SET status = 'CERTIFIED', certificate_id = :certificateId WHERE id = :userActivityId")
    void markAsCertified(int userActivityId, int certificateId);

    @Query("SELECT COUNT(*) FROM user_activities WHERE activity_id = :activityId")
    int getVolunteerCountForActivity(int activityId);

    @Query("SELECT COUNT(*) FROM user_activities WHERE user_id = :userId AND status = 'CERTIFIED'")
    int getCompletedActivitiesCount(int userId);
} 