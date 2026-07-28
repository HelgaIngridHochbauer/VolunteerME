package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.projectpmd_volunteerme.data.model.Organization;

import java.util.List;

@Dao
public interface OrganizationDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Organization organization);
    
    @Update
    void update(Organization organization);
    
    @Delete
    void delete(Organization organization);
    
    @Query("SELECT * FROM organizations WHERE id = :id")
    LiveData<Organization> getOrganizationById(int id);
    
    @Query("SELECT * FROM organizations WHERE user_id = :userId LIMIT 1")
    LiveData<Organization> getOrganizationByUserId(long userId);
    
    @Query("SELECT * FROM organizations WHERE user_id = :userId LIMIT 1")
    Organization getOrganizationByUserIdSync(long userId);
    
    @Query("SELECT * FROM organizations")
    LiveData<List<Organization>> getAllOrganizations();
    
    @Query("SELECT * FROM organizations WHERE name LIKE '%' || :query || '%'")
    LiveData<List<Organization>> searchOrganizations(String query);
} 