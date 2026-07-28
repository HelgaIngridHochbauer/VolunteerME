package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.projectpmd_volunteerme.data.model.User;

import java.util.List;

@Dao
public interface UserDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(User user);
    
    @Update
    void update(User user);
    
    @Delete
    void delete(User user);
    
    @Query("SELECT * FROM users")
    LiveData<List<User>> getAllUsers();
    
    @Query("SELECT * FROM users WHERE id = :userId")
    LiveData<User> getUserById(long userId);
    
    @Query("SELECT * FROM users WHERE id = :userId")
    User getUserByIdSync(long userId);
    
    @Query("SELECT * FROM users WHERE email = :email")
    LiveData<User> getUserByEmail(String email);
    
    @Query("SELECT * FROM users WHERE email = :email")
    User getUserByEmailSync(String email);
    
    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    User login(String email, String password);
    
    @Query("SELECT * FROM users WHERE role = 'ORGANIZATION'")
    LiveData<List<User>> getOrganizationUsers();

    @Query("SELECT * FROM users WHERE role = 'VOLUNTEER'")
    LiveData<List<User>> getVolunteerUsers();
    
    @Query("UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = :userId")
    void updateLastLogin(long userId);
    
    @Query("SELECT COUNT(*) FROM users")
    int getCount();
} 