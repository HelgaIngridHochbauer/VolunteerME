package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.projectpmd_volunteerme.data.model.Volunteer;

import java.util.List;

/**
 * Data Access Object for Volunteer entity
 */
@Dao
public interface VolunteerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Volunteer volunteer);
    
    @Update
    void update(Volunteer volunteer);
    
    @Delete
    void delete(Volunteer volunteer);
    
    @Query("SELECT * FROM volunteers WHERE id = :id")
    LiveData<Volunteer> getVolunteerById(int id);
    
    @Query("SELECT * FROM volunteers WHERE id = :id")
    Volunteer getVolunteerByIdSync(int id);
    
    @Query("SELECT * FROM volunteers WHERE user_id = :userId")
    LiveData<Volunteer> getVolunteerByUserId(long userId);
    
    @Query("SELECT * FROM volunteers WHERE user_id = :userId")
    Volunteer getVolunteerByUserIdSync(long userId);
    
    @Query("SELECT * FROM volunteers")
    LiveData<List<Volunteer>> getAllVolunteers();
    
    @Query("UPDATE volunteers SET xp_points = xp_points + :points WHERE id = :id")
    void addXpPoints(int id, int points);
    
    @Query("UPDATE volunteers SET total_hours = total_hours + :hours WHERE id = :id")
    void addHours(int id, int hours);
    
    @Query("UPDATE volunteers SET bamboo_level = :level WHERE id = :id")
    void updateBambooLevel(int id, int level);
    
    @Query("SELECT * FROM volunteers ORDER BY xp_points DESC LIMIT :limit")
    LiveData<List<Volunteer>> getTopVolunteers(int limit);
    
    @Query("SELECT * FROM volunteers WHERE skills LIKE '%' || :skill || '%'")
    LiveData<List<Volunteer>> getVolunteersBySkill(String skill);
    
    @Query("SELECT COUNT(*) FROM volunteers")
    int getVolunteerCount();
    
    @Transaction
    @Query("SELECT v.* FROM volunteers v INNER JOIN users u ON v.user_id = u.id WHERE u.full_name LIKE '%' || :name || '%'")
    LiveData<List<Volunteer>> searchVolunteersByName(String name);
} 